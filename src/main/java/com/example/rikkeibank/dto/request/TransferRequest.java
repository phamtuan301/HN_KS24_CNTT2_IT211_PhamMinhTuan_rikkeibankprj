package com.example.rikkeibank.dto.request;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferRequest {

    @NotNull(message = "Tài khoản nguồn không được để trống")
    private Long fromAccountId;

    @NotNull(message = "Tài khoản đích không được để trống")
    private Long toAccountId;

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "1000", message = "Số tiền tối thiểu là 1.000 VND")
    @DecimalMax(value = "500000000", message = "Số tiền tối đa là 500.000.000 VND/giao dịch")
    private BigDecimal amount;

    @Size(max = 200, message = "Nội dung chuyển khoản tối đa 200 ký tự")
    private String description;

    // PIN 6 chữ số để xác nhận giao dịch
    @NotBlank(message = "PIN giao dịch không được để trống")
    @Pattern(regexp = "^\\d{6}$", message = "PIN phải là 6 chữ số")
    private String transactionPin;
}

