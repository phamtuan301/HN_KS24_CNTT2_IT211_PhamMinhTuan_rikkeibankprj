package com.example.rikkeibank.controller;
import com.example.rikkeibank.dto.request.KycUploadRequest;
import com.example.rikkeibank.dto.response.KycResponse;
import com.example.rikkeibank.service.KycService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/kyc")
@RequiredArgsConstructor
public class KycController {

    private final KycService kycService;

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<KycResponse> upload(
            @ModelAttribute KycUploadRequest request
    ) {

        Long userId = 1L; // lấy từ JWT

        return ResponseEntity.ok(
                kycService.uploadKyc(
                        userId,
                        request
                )
        );
    }
}