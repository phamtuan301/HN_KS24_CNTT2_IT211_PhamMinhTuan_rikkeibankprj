package com.example.rikkeibank.controller;

import com.example.rikkeibank.dto.request.KycApprovalRequest;
import com.example.rikkeibank.dto.request.KycUploadRequest;
import com.example.rikkeibank.dto.response.ApiResponse;
import com.example.rikkeibank.dto.response.KycResponse;
import com.example.rikkeibank.entity.KycProfile;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.service.KycService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class KycController {

    private final KycService kycService;

    // =========================
    // CUSTOMER
    // =========================

    @PostMapping(
            value = "/customer/kyc/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<ApiResponse<KycResponse>> uploadKyc(
            @Valid @ModelAttribute KycUploadRequest request,
            @AuthenticationPrincipal User user
    ) {

        KycResponse response =
                kycService.uploadKyc(
                        user.getId(),
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Nộp hồ sơ eKYC thành công",
                        response
                )
        );
    }

    @GetMapping("/customer/kyc/me")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<ApiResponse<KycResponse>> getMyKyc(
            @AuthenticationPrincipal User user
    ) {

        KycResponse response =
                kycService.getMyKyc(
                        user.getId()
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy thông tin KYC thành công",
                        response
                )
        );
    }

    // =========================
    // STAFF
    // =========================

    @GetMapping("/staff/kyc/pending")
    @PreAuthorize("hasAuthority('ROLE_STAFF')")
    public ResponseEntity<ApiResponse<Page<KycResponse>>> getPendingKyc(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt").ascending()
                );

        Page<KycResponse> result =
                kycService.getPendingKyc(pageable);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy danh sách hồ sơ chờ duyệt thành công",
                        result
                )
        );
    }

    @GetMapping("/staff/kyc/{id}")
    @PreAuthorize("hasAuthority('ROLE_STAFF')")
    public ResponseEntity<ApiResponse<KycResponse>> getKycDetail(
            @PathVariable Long id
    ) {

        KycResponse response =
                kycService.getKycById(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy chi tiết hồ sơ thành công",
                        response
                )
        );
    }

    @PutMapping("/staff/kyc/{id}/approve")
    @PreAuthorize("hasAuthority('ROLE_STAFF')")
    public ResponseEntity<ApiResponse<KycResponse>> approveKyc(
            @PathVariable Long id,
            @Valid @RequestBody KycApprovalRequest request
    ) {

        if (request.getStatus() == KycProfile.Status.CONFIRM) {

            kycService.approve(id);

        } else {

            kycService.reject(id);
        }

        KycResponse response =
                kycService.getKycById(id);

        String message =
                request.getStatus() == KycProfile.Status.CONFIRM
                        ? "Phê duyệt hồ sơ thành công"
                        : "Từ chối hồ sơ thành công";

        return ResponseEntity.ok(
                ApiResponse.success(
                        message,
                        response
                )
        );
    }
}