package com.example.rikkeibank.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "token_blacklist")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenBlackList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Lưu AccessToken đã bị thu hồi khi logout
    @Column(nullable = false, length = 1000)
    private String accessToken;

    // Thời điểm token gốc hết hạn — dùng để cleanup DB về sau
    @Column(nullable = false)
    private LocalDateTime expiryAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime blacklistedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        blacklistedAt = LocalDateTime.now();
    }
}

