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
public class TransactionResponseDto {

    private Long id;
    private String transactionCode;
    private BigDecimal amount;
    private String description;
    private String status;

    // Thông tin tài khoản gửi/nhận
    private String fromAccountNumber;
    private String toAccountNumber;

    // DEBIT = trừ tiền (gửi đi) | CREDIT = cộng tiền (nhận về)
    // Được tính trong Service dựa trên accountId đang xem
    private String transactionType;

    private LocalDateTime createdAt;
}

