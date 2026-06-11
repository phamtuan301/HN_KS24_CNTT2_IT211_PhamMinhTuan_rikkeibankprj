package com.example.rikkeibank.service;
import com.example.rikkeibank.dto.request.KycUploadRequest;
import com.example.rikkeibank.dto.response.KycResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface KycService {

    KycResponse uploadKyc(Long userId, KycUploadRequest request);

    void approve(Long kycId);

    void reject(Long kycId);

    KycResponse getMyKyc(Long userId);

    Page<KycResponse> getPendingKyc(Pageable pageable);

    KycResponse getKycById(Long kycId);
}
