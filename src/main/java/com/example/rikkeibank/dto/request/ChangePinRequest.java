package com.example.rikkeibank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePinRequest {

    @NotBlank(message = "PIN hiện tại không được để trống")
    @Pattern(regexp = "^\\d{6}$", message = "PIN phải là 6 chữ số")
    private String currentPin;

    @NotBlank(message = "PIN mới không được để trống")
    @Pattern(regexp = "^\\d{6}$", message = "PIN phải là 6 chữ số")
    private String newPin;

    @NotBlank(message = "Xác nhận PIN không được để trống")
    private String confirmNewPin;
}

