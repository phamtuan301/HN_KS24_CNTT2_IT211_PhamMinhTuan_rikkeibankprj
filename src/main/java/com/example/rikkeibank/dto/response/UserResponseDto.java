package com.example.rikkeibank.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * DTO dùng làm target cho JPQL Constructor Projection trong UserRepository.
 * Constructor phải khớp CHÍNH XÁC về thứ tự và kiểu dữ liệu với câu JPQL.
 */
@Getter
@Setter
@AllArgsConstructor
public class UserResponseDto {

    private Long id;
    private String username;
    private String email;
    private String phoneNumber;
    private Boolean isActive;
    private Boolean isKyc;
    private String roleName;
    private LocalDateTime createdAt;
}

