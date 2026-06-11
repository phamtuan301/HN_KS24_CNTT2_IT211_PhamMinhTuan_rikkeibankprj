package com.example.rikkeibank.service.impl;
import com.example.rikkeibank.dto.request.KycUploadRequest;
import com.example.rikkeibank.dto.response.KycResponse;
import com.example.rikkeibank.entity.KycProfile;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.exception.ResourceNotFoundException;
import com.example.rikkeibank.repository.KycProfileRepository;
import com.example.rikkeibank.repository.UserRepository;
import com.example.rikkeibank.service.CloudStorageService;
import com.example.rikkeibank.service.KycService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class KycServiceImpl implements KycService {
    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of(
                    "image/jpeg",
                    "image/jpg",
                    "image/png"
            );

    private final KycProfileRepository kycRepository;
    private final UserRepository userRepository;
    private final CloudStorageService cloudStorageService;

    @Override
    @Transactional
    public KycResponse uploadKyc(
            Long userId,
            KycUploadRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy user với id: " + userId
                        ));

        validateFile(request.getIdCardFront());

        kycRepository.findByUserId(userId)
                .ifPresent(existing -> {

                    if (existing.getStatus() != KycProfile.Status.REJECT) {

                        throw new IllegalStateException(
                                "Hồ sơ KYC đã tồn tại với trạng thái: "
                                        + existing.getStatus()
                        );
                    }
                });

        if (!kycRepository.existsByUserId(userId)
                && kycRepository.existsByIdNumber(request.getIdNumber())) {

            throw new IllegalArgumentException(
                    "Số CCCD/Passport đã tồn tại"
            );
        }

        String imageUrl =
                cloudStorageService.uploadFile(
                        request.getIdCardFront()
                );

        KycProfile profile =
                kycRepository.findByUserId(userId)
                        .orElse(
                                KycProfile.builder()
                                        .user(user)
                                        .build()
                        );

        profile.setIdNumber(request.getIdNumber());
        profile.setFullName(request.getFullName());
        profile.setDob(request.getDob());
        profile.setSex(request.getSex());
        profile.setAddress(request.getAddress());
        profile.setIdCardFrontUrl(imageUrl);

        profile.setStatus(KycProfile.Status.PENDING);
        profile.setVerifiedAt(null);

        profile = kycRepository.save(profile);

        log.info(
                "[KYC] User {} submitted KYC",
                user.getUsername()
        );

        return mapToResponse(profile);
    }

    @Override
    @Transactional
    public void approve(Long kycId) {

        KycProfile profile = findKycOrThrow(kycId);

        if (profile.getStatus() != KycProfile.Status.PENDING) {

            throw new IllegalStateException(
                    "Hồ sơ đã được xử lý trước đó với trạng thái: "
                            + profile.getStatus()
            );
        }

        profile.setStatus(KycProfile.Status.CONFIRM);
        profile.setVerifiedAt(LocalDateTime.now());

        User user = profile.getUser();
        user.setIsKyc(true);

        userRepository.save(user);
        kycRepository.save(profile);

        log.info("[KYC] Approved profile {}", kycId);
    }

    @Override
    @Transactional
    public void reject(Long kycId) {

        KycProfile profile = findKycOrThrow(kycId);

        if (profile.getStatus() != KycProfile.Status.PENDING) {

            throw new IllegalStateException(
                    "Hồ sơ đã được xử lý trước đó với trạng thái: "
                            + profile.getStatus()
            );
        }

        profile.setStatus(KycProfile.Status.REJECT);
        profile.setVerifiedAt(LocalDateTime.now());

        User user = profile.getUser();
        user.setIsKyc(false);

        userRepository.save(user);
        kycRepository.save(profile);

        log.info("[KYC] Rejected profile {}", kycId);
    }

    @Override
    @Transactional(readOnly = true)
    public KycResponse getMyKyc(Long userId) {

        KycProfile profile =
                kycRepository.findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Không tìm thấy hồ sơ KYC"
                                ));

        return mapToResponse(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KycResponse> getPendingKyc(
            Pageable pageable
    ) {

        return kycRepository
                .findByStatus(
                        KycProfile.Status.PENDING,
                        pageable
                )
                .map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public KycResponse getKycById(
            Long kycId
    ) {

        return mapToResponse(
                findKycOrThrow(kycId)
        );
    }

    private KycProfile findKycOrThrow(Long id) {

        return kycRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy hồ sơ KYC với id: " + id
                        ));
    }

    private void validateFile(
            MultipartFile file
    ) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Vui lòng tải lên ảnh CCCD"
            );
        }

        if (file.getSize() > 5 * 1024 * 1024) {

            throw new IllegalArgumentException(
                    "Kích thước file vượt quá giới hạn 5MB"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null
                || !ALLOWED_CONTENT_TYPES.contains(
                contentType.toLowerCase()
        )) {

            throw new IllegalArgumentException(
                    "Chỉ chấp nhận file JPG, JPEG hoặc PNG"
            );
        }
    }

    private KycResponse mapToResponse(
            KycProfile profile
    ) {

        return KycResponse.builder()
                .id(profile.getId())
                .idNumber(profile.getIdNumber())
                .fullName(profile.getFullName())
                .dob(profile.getDob())
                .sex(profile.getSex())
                .address(profile.getAddress())
                .idCardFrontUrl(profile.getIdCardFrontUrl())
                .status(profile.getStatus())
                .verifiedAt(profile.getVerifiedAt())
                .createdAt(profile.getCreatedAt())
                .userId(profile.getUser().getId())
                .username(profile.getUser().getUsername())
                .build();
    }

}
