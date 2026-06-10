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
public class BalanceResponseDto {

    private String accountNumber;
    private BigDecimal balance;
    private String currency;
    private LocalDateTime queriedAt;
}

