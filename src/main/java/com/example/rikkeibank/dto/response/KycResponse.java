package com.example.rikkeibank.dto.response;
import com.example.rikkeibank.entity.KycProfile;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class KycResponse {

    private Long id;
    private String idNumber;
    private String fullName;
    private LocalDate dob;
    private String sex;
    private String address;
    private String idCardFrontUrl;

    // PENDING | CONFIRM | REJECT
    private KycProfile.Status status;

    private LocalDateTime verifiedAt;
    private LocalDateTime createdAt;

    // Thông tin chủ hồ sơ — hữu ích khi Staff xem danh sách
    private Long userId;
    private String username;
}
