package com.example.rikkeibank.controller;
import com.example.rikkeibank.dto.request.ChangePasswordRequest;
import com.example.rikkeibank.dto.request.LoginRequest;
import com.example.rikkeibank.dto.request.RefreshTokenRequest;
import com.example.rikkeibank.dto.request.RegisterRequest;
import com.example.rikkeibank.dto.response.ApiResponse;
import com.example.rikkeibank.dto.response.AuthResponse;
import com.example.rikkeibank.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/register  (public)
     * FR-04: Khách hàng tự đăng ký
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng ký thành công", response));
    }

    /**
     * POST /api/auth/login  (public)
     * FR-01: Đăng nhập, nhận AccessToken + RefreshToken
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", response));
    }

    /**
     * POST /api/auth/refresh  (public)
     * FR-02: Dùng RefreshToken để xin AccessToken mới
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Cấp lại token thành công", response));
    }

    /**
     * POST /api/auth/logout  (authenticated)
     * FR-03: Đăng xuất, đưa AccessToken vào Blacklist
     * Header: Authorization: Bearer <token>
     */
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest request
    ) {

        String authHeader =
                request.getHeader("Authorization");

        if (authHeader == null
                || !authHeader.startsWith("Bearer ")) {

            throw new IllegalArgumentException(
                    "Authorization header không hợp lệ"
            );
        }

        String accessToken =
                authHeader.substring(7);

        authService.logout(accessToken);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Đăng xuất thành công"
                )
        );
    }

    /**
     * PUT /api/auth/change-password  (authenticated)
     * FR-10: Đổi mật khẩu
     */
    @PutMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        authService.changePassword(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công"));
    }
}

