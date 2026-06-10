package com.example.rikkeibank.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {

    // Tất cả field đều optional khi update
    // null = không thay đổi field đó

    @Email(message = "Email không đúng định dạng")
    private String email;

    @Pattern(regexp = "^(0[35789]\\d{8})$", message = "Số điện thoại không hợp lệ")
    private String phoneNumber;

    // true = mở khóa, false = khóa tài khoản
    private Boolean isActive;
}

