package com.example.rikkeibank.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AccountCreateRequest {

    @NotNull(message = "userId không được để trống")
    private Long userId;

    // Số dư ban đầu khi mở tài khoản (có thể là 0)
    @NotNull(message = "Số dư ban đầu không được để trống")
    @DecimalMin(value = "0.0", inclusive = true, message = "Số dư ban đầu không được âm")
    private BigDecimal initialBalance;

    // Mã PIN 6 chữ số
    @NotBlank(message = "PIN không được để trống")
    @Pattern(regexp = "^\\d{6}$", message = "PIN phải là 6 chữ số")
    private String transactionPin;

    // Mặc định VND nếu không truyền
    private String currency = "VND";
}

