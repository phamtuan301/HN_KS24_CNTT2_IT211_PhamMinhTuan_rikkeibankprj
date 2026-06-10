package com.example.rikkeibank.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponseDto {

    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    private String currency;
    private Boolean active;

    // Thông tin chủ tài khoản (không expose toàn bộ User entity)
    private Long userId;
    private String username;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

