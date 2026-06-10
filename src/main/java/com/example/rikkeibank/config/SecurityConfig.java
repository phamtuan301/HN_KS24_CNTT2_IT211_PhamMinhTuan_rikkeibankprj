package com.example.rikkeibank.config;

import com.example.rikkeibank.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // cho phép dùng @PreAuthorize trên Controller
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Tắt CSRF — không cần với Stateless JWT API
                .csrf(AbstractHttpConfigurer::disable)

                // Stateless session — không tạo HttpSession
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Ma trận phân quyền (Authorization Matrix)
                .authorizeHttpRequests(auth -> auth

                        // Public endpoints — không cần token
                        .requestMatchers(
                                "/api/auth/**",
                                "/api/v1/kyc/upload"
                        ).permitAll()

                        // Admin only
                        .requestMatchers("/api/v1/admin/**")
                        .hasAuthority("ROLE_ADMIN")

                        // Staff only
                        .requestMatchers("/api/v1/staff/**")
                        .hasAuthority("ROLE_STAFF")

                        // Customer only
                        .requestMatchers("/api/v1/customer/**")
                        .hasAuthority("ROLE_CUSTOMER")

                        // Tất cả request còn lại phải authenticated
                        .anyRequest().authenticated()
                )

                // Đặt JwtAuthFilter chạy TRƯỚC filter username/password mặc định
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

                .authenticationProvider(authenticationProvider());

        return http.build();
    }

    /**
     * Provider xác thực: dùng UserDetailsService + BCrypt để đối chiếu password.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    /**
     * BCrypt strength 12 — theo yêu cầu SRS (strength 10+).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * AuthenticationManager — inject vào AuthService để gọi authenticate().
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

