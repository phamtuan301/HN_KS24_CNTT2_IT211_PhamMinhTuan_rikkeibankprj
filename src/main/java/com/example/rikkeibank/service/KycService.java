package com.example.rikkeibank.service;
import com.example.rikkeibank.dto.request.KycUploadRequest;
import com.example.rikkeibank.dto.response.KycResponse;

public interface KycService {

    KycResponse uploadKyc(
            Long userId,
            KycUploadRequest request
    );

    void approve(Long kycId);

    void reject(Long kycId);
    KycResponse getMyKyc(Long userId);
}
