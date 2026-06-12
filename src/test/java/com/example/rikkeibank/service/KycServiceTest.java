
package com.example.rikkeibank.service;

import com.example.rikkeibank.dto.request.KycUploadRequest;
import com.example.rikkeibank.dto.response.KycResponse;
import com.example.rikkeibank.entity.KycProfile;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.exception.ResourceNotFoundException;
import com.example.rikkeibank.repository.KycProfileRepository;
import com.example.rikkeibank.repository.UserRepository;
import com.example.rikkeibank.service.impl.KycServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KycServiceTest {

    @Mock
    KycProfileRepository kycRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    CloudStorageService cloudStorageService;

    @InjectMocks
    KycServiceImpl kycService;

    @Test
    void uploadKyc_success() {

        User user = User.builder()
                .id(1L)
                .username("tuan")
                .build();

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "cccd.jpg",
                        "image/jpeg",
                        "abc".getBytes()
                );

        KycUploadRequest request =
                new KycUploadRequest();

        request.setIdNumber("012345678");
        request.setFullName("Pham Tuan");
        request.setIdCardFront(file);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(cloudStorageService.uploadFile(file))
                .thenReturn("url");

        when(kycRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        KycResponse response =
                kycService.uploadKyc(1L, request);

        assertNotNull(response);
    }

    @Test
    void uploadKyc_userNotFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> kycService.uploadKyc(
                        1L,
                        new KycUploadRequest()
                )
        );
    }

    @Test
    void getMyKyc_success() {

        User user = User.builder()
                .id(1L)
                .username("tuan")
                .build();

        KycProfile profile =
                KycProfile.builder()
                        .id(1L)
                        .user(user)
                        .build();

        when(kycRepository.findByUserId(1L))
                .thenReturn(Optional.of(profile));

        KycResponse response =
                kycService.getMyKyc(1L);

        assertEquals(1L,
                response.getId());
    }

    @Test
    void approve_success() {

        User user = User.builder()
                .build();

        KycProfile profile =
                KycProfile.builder()
                        .id(1L)
                        .user(user)
                        .status(KycProfile.Status.PENDING)
                        .build();

        when(kycRepository.findById(1L))
                .thenReturn(Optional.of(profile));

        kycService.approve(1L);

        verify(kycRepository)
                .save(profile);
    }

    @Test
    void reject_success() {

        User user = User.builder()
                .build();

        KycProfile profile =
                KycProfile.builder()
                        .id(1L)
                        .user(user)
                        .status(KycProfile.Status.PENDING)
                        .build();

        when(kycRepository.findById(1L))
                .thenReturn(Optional.of(profile));

        kycService.reject(1L);

        verify(kycRepository)
                .save(profile);
    }
}


