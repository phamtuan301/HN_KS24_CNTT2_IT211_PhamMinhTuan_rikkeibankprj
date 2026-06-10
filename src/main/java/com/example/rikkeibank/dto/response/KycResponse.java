package com.example.rikkeibank.dto.response;
import com.example.rikkeibank.entity.KycProfile;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class KycResponse {

    private Long id;

    private String idNumber;

    private String fullName;

    private String idCardFrontUrl;

    private KycProfile.Status status;

    private LocalDateTime createdAt;
}
