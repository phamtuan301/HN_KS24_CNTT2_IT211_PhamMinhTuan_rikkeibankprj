package com.example.rikkeibank.service.impl;

import com.example.rikkeibank.dto.request.KycUploadRequest;
import com.example.rikkeibank.dto.response.KycResponse;
import com.example.rikkeibank.entity.KycProfile;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.repository.KycProfileRepository;
import com.example.rikkeibank.repository.UserRepository;
import com.example.rikkeibank.service.CloudStorageService;
import com.example.rikkeibank.service.KycService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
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
                .orElseThrow(
                        () -> new RuntimeException("User not found")
                );

        validateFile(request.getIdCardFront());

        kycRepository.findByUserId(userId)
                .ifPresent(existing -> {

                    if (existing.getStatus()
                            != KycProfile.Status.REJECT) {

                        throw new RuntimeException(
                                "KYC profile already exists with status "
                                        + existing.getStatus()
                        );
                    }
                });

        if (!kycRepository.existsByUserId(userId)
                && kycRepository.existsByIdNumber(
                request.getIdNumber()
        )) {

            throw new RuntimeException(
                    "ID Number already exists"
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

        profile.setIdNumber(
                request.getIdNumber()
        );

        profile.setFullName(
                request.getFullName()
        );

        profile.setDob(
                request.getDob()
        );

        profile.setSex(
                request.getSex()
        );

        profile.setAddress(
                request.getAddress()
        );

        profile.setIdCardFrontUrl(
                imageUrl
        );

        profile.setStatus(
                KycProfile.Status.PENDING
        );

        profile.setVerifiedAt(
                null
        );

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

        KycProfile profile =
                findKycOrThrow(kycId);

        if (profile.getStatus()
                != KycProfile.Status.PENDING) {

            throw new RuntimeException(
                    "KYC already processed"
            );
        }

        profile.setStatus(
                KycProfile.Status.CONFIRM
        );

        profile.setVerifiedAt(
                LocalDateTime.now()
        );

        User user = profile.getUser();

        user.setIsKyc(true);

        userRepository.save(user);

        kycRepository.save(profile);

        log.info(
                "[KYC] Approved profile {}",
                kycId
        );
    }

    @Override
    @Transactional
    public void reject(Long kycId) {

        KycProfile profile =
                findKycOrThrow(kycId);

        if (profile.getStatus()
                != KycProfile.Status.PENDING) {

            throw new RuntimeException(
                    "KYC already processed"
            );
        }

        profile.setStatus(
                KycProfile.Status.REJECT
        );

        profile.setVerifiedAt(
                LocalDateTime.now()
        );

        User user = profile.getUser();

        user.setIsKyc(false);

        userRepository.save(user);

        kycRepository.save(profile);

        log.info(
                "[KYC] Rejected profile {}",
                kycId
        );
    }

    @Override
    @Transactional
    public KycResponse getMyKyc(Long userId) {

        KycProfile profile =
                kycRepository.findByUserId(userId)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "KYC profile not found"
                                )
                        );

        return mapToResponse(profile);
    }

    @Transactional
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

    @Transactional
    public KycResponse getKycById(
            Long kycId
    ) {

        return mapToResponse(
                findKycOrThrow(kycId)
        );
    }

    private KycProfile findKycOrThrow(
            Long id
    ) {

        return kycRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "KYC profile not found"
                        )
                );
    }

    private void validateFile(
            MultipartFile file
    ) {

        if (file == null || file.isEmpty()) {

            throw new RuntimeException(
                    "File is required"
            );
        }

        if (file.getSize()
                > 5 * 1024 * 1024) {

            throw new RuntimeException(
                    "File size exceeds 5MB"
            );
        }

        String contentType =
                file.getContentType();

        if (contentType == null
                || !ALLOWED_CONTENT_TYPES.contains(
                contentType.toLowerCase()
        )) {

            throw new RuntimeException(
                    "Only JPG, JPEG, PNG allowed"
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
                .idCardFrontUrl(
                        profile.getIdCardFrontUrl()
                )
                .status(profile.getStatus())
                .createdAt(
                        profile.getCreatedAt()
                )
                .build();
    }
}