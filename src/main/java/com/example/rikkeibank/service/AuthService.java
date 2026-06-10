package com.example.rikkeibank.service;
import com.example.rikkeibank.dto.request.ChangePasswordRequest;
import com.example.rikkeibank.dto.request.LoginRequest;
import com.example.rikkeibank.dto.request.RefreshTokenRequest;
import com.example.rikkeibank.dto.request.RegisterRequest;
import com.example.rikkeibank.dto.response.AuthResponse;

public interface AuthService {

    // FR-04: Đăng ký tài khoản mới (public)
    AuthResponse register(RegisterRequest request);

    // FR-01: Đăng nhập, cấp JWT (public)
    AuthResponse login(LoginRequest request);

    // FR-02: Xoay vòng AccessToken bằng RefreshToken (public)
    AuthResponse refreshToken(RefreshTokenRequest request);

    // FR-03: Đăng xuất, đưa AccessToken vào Blacklist (authenticated)
    void logout(String accessToken);

    // FR-10: Đổi mật khẩu (authenticated)
    void changePassword(String username, ChangePasswordRequest request);
}

