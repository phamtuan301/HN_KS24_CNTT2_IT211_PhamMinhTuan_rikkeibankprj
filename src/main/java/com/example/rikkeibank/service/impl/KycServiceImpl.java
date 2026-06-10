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
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class KycServiceImpl implements KycService {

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

        if (kycRepository.existsByUserId(userId)) {
            throw new RuntimeException(
                    "User already submitted KYC"
            );
        }

        if (kycRepository.existsByIdNumber(
                request.getIdNumber()
        )) {

            throw new RuntimeException(
                    "ID Number already exists"
            );
        }

        validateFile(request.getIdCardFront());

        String imageUrl =
                cloudStorageService.uploadFile(
                        request.getIdCardFront()
                );

        KycProfile profile =
                KycProfile.builder()
                        .idNumber(request.getIdNumber())
                        .fullName(request.getFullName())
                        .dob(LocalDate.parse(request.getDob()))
                        .sex(request.getSex())
                        .address(request.getAddress())
                        .idCardFrontUrl(imageUrl)
                        .status(KycProfile.Status.PENDING)
                        .user(user)
                        .build();

        profile = kycRepository.save(profile);

        return KycResponse.builder()
                .id(profile.getId())
                .idNumber(profile.getIdNumber())
                .fullName(profile.getFullName())
                .idCardFrontUrl(profile.getIdCardFrontUrl())
                .status(profile.getStatus())
                .createdAt(profile.getCreatedAt())
                .build();
    }
    @Override
    @Transactional
    public void approve(Long kycId) {

        KycProfile profile =
                kycRepository.findById(kycId)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "KYC profile not found"
                                )
                        );

        profile.setStatus(KycProfile.Status.CONFIRM);
        profile.setVerifiedAt(LocalDateTime.now());

        User user = profile.getUser();

        user.setIsKyc(true);

        userRepository.save(user);

        kycRepository.save(profile);
    }

    @Override
    @Transactional
    public void reject(Long kycId) {

        KycProfile profile =
                kycRepository.findById(kycId)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "KYC profile not found"
                                )
                        );

        profile.setStatus(KycProfile.Status.REJECT);

        profile.setVerifiedAt(
                LocalDateTime.now()
        );

        User user = profile.getUser();

        user.setIsKyc(false);

        userRepository.save(user);

        kycRepository.save(profile);
    }

    private void validateFile(
            org.springframework.web.multipart.MultipartFile file
    ) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is required");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException(
                    "File size exceeds 5MB"
            );
        }

        String contentType =
                file.getContentType();

        if (!(
                "image/jpeg".equals(contentType)
                        || "image/png".equals(contentType)
                        || "image/jpg".equals(contentType)
        )) {

            throw new RuntimeException(
                    "Only JPG, JPEG, PNG allowed"
            );
        }
    }

    @Override
    public KycResponse getMyKyc(Long userId) {

        KycProfile profile =
                kycRepository
                        .findByUserId(userId)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "KYC profile not found"
                                )
                        );

        return KycResponse.builder()
                .id(profile.getId())
                .idNumber(profile.getIdNumber())
                .fullName(profile.getFullName())
                .idCardFrontUrl(profile.getIdCardFrontUrl())
                .status(profile.getStatus())
                .createdAt(profile.getCreatedAt())
                .build();
    }
}
