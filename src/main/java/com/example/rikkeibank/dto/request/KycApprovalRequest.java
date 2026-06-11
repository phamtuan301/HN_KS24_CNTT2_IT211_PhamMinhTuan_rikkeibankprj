package com.example.rikkeibank.dto.request;
import com.example.rikkeibank.entity.KycProfile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * Body để Staff phê duyệt / từ chối hồ sơ eKYC (FR-09)
 */
@Getter
@Setter
public class KycApprovalRequest {

    // Chỉ chấp nhận CONFIRM hoặc REJECT — khớp với enum KycProfile.Status
    @NotBlank(message = "status không được để trống")
    @Pattern(regexp = "CONFIRM|REJECT", message = "status phải là CONFIRM hoặc REJECT")
    private KycProfile.Status status;

    // Lý do từ chối (tùy chọn) — hữu ích khi status = REJECT
    private String note;
}

