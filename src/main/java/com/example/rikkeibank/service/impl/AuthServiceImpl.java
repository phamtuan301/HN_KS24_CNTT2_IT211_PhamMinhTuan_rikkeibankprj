package com.example.rikkeibank.service.impl;
import com.example.rikkeibank.dto.request.ChangePasswordRequest;
import com.example.rikkeibank.dto.request.LoginRequest;
import com.example.rikkeibank.dto.request.RefreshTokenRequest;
import com.example.rikkeibank.dto.request.RegisterRequest;
import com.example.rikkeibank.dto.response.AuthResponse;
import com.example.rikkeibank.entity.RefreshToken;
import com.example.rikkeibank.entity.Role;
import com.example.rikkeibank.entity.TokenBlackList;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.exception.ResourceNotFoundException;
import com.example.rikkeibank.repository.RefreshTokenRepository;
import com.example.rikkeibank.repository.RoleRepository;
import com.example.rikkeibank.repository.TokenBlackListRepository;
import com.example.rikkeibank.repository.UserRepository;
import com.example.rikkeibank.security.JwtService;
import com.example.rikkeibank.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository           userRepository;
    private final RoleRepository           roleRepository;
    private final RefreshTokenRepository   refreshTokenRepository;
    private final TokenBlackListRepository tokenBlackListRepository;
    private final JwtService               jwtService;
    private final PasswordEncoder          passwordEncoder;
    private final AuthenticationManager    authenticationManager;

    @Value("${jwt.refresh-token-expiration:86400000}")
    private long refreshTokenExpiration;

    // -------  FR-04: Đăng ký  -------

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng: " + request.getEmail());
        }

        Role role = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> new ResourceNotFoundException("Role CUSTOMER chưa được khởi tạo"));

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .isActive(true)
                .isKyc(false)
                .role(role)
                .build();

        User saved = userRepository.save(user);
        log.info("[AUTH] Đăng ký thành công: username={}", saved.getUsername());
        return buildAuthResponse(saved);
    }

    // -------  FR-01: Đăng nhập  -------

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        // AuthenticationManager tự gọi UserDetailsService + BCrypt verify
        // Sai thông tin -> BadCredentialsException -> 401
        // Bị khóa      -> DisabledException        -> 403
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(), request.getPassword()));

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User không tồn tại"));

        // Thu hồi RefreshToken cũ trước khi cấp mới
        refreshTokenRepository.deleteByUserId(user.getId());

        log.info("[AUTH] Đăng nhập thành công: username={}", user.getUsername());
        return buildAuthResponse(user);
    }

    // -------  FR-02: Refresh Token  -------

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token không hợp lệ"));

        if (Boolean.TRUE.equals(refreshToken.getRevoked())) {
            throw new IllegalArgumentException("Refresh token đã bị thu hồi");
        }
        if (refreshToken.isExpired()) {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            throw new IllegalArgumentException("Refresh token đã hết hạn, vui lòng đăng nhập lại");
        }

        User user = refreshToken.getUser();

        // Thu hồi token cũ, cấp cặp mới
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        log.info("[AUTH] Cấp lại AccessToken: username={}", user.getUsername());
        return buildAuthResponse(user);
    }

    // -------  FR-03: Logout  -------

    @Override
    @Transactional
    public void logout(String accessToken) {
        LocalDateTime expiryAt = jwtService.extractExpiration(accessToken)
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        tokenBlackListRepository.save(
                TokenBlackList.builder()
                        .accessToken(accessToken)
                        .expiryAt(expiryAt)
                        .build()
        );

        String username = jwtService.extractUsername(accessToken);
        userRepository.findByUsername(username)
                .ifPresent(u -> refreshTokenRepository.deleteByUserId(u.getId()));

        log.info("[AUTH] Logout thành công: username={}", username);
    }

    // -------  FR-10: Đổi mật khẩu  -------

    @Override
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User không tồn tại"));

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException("Mật khẩu mới và xác nhận không khớp");
        }
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không chính xác");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu mới không được trùng mật khẩu cũ");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        refreshTokenRepository.deleteByUserId(user.getId());

        log.info("[AUTH] Đổi mật khẩu thành công: username={}", username);
    }

    // -------  Private helper  -------

    /**
     * Sinh cặp AccessToken + RefreshToken, lưu RefreshToken vào DB,
     * đóng gói thành AuthResponse. Dùng chung cho register/login/refresh.
     */
    private AuthResponse buildAuthResponse(User user) {
        String accessToken    = jwtService.generateAccessToken(user);
        String rawRefreshToken = UUID.randomUUID().toString();

        refreshTokenRepository.save(
                RefreshToken.builder()
                        .token(rawRefreshToken)
                        .expiryDate(Instant.now().plusMillis(refreshTokenExpiration))
                        .revoked(false)
                        .user(user)
                        .build()
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .username(user.getUsername())
                .role(user.getRole().getName())
                .build();
    }
}
