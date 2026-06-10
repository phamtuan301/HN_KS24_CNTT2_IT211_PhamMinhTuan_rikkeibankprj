package com.example.rikkeibank.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kyc_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KycProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20)
    private String idNumber;       // Số CCCD/Passport

    @Column(length = 100)
    private String fullName;

    @Column
    private LocalDate dob;         // Ngày sinh

    @Column(length = 10)
    private String sex;

    @Column(length = 255)
    private String address;

    // URL ảnh CCCD mặt trước — lưu sau khi upload Cloudinary
    @Column(length = 500)
    private String idCardFrontUrl;

    // Enum state machine: PENDING → CONFIRM | REJECT
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    // Thời điểm Staff phê duyệt / từ chối
    @Column
    private LocalDateTime verifiedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Quan hệ 1-1 với User
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // -------  Enum Status  -------

    public enum Status {
        PENDING,   // Vừa nộp, chờ duyệt
        CONFIRM,   // Đã xác thực → user.isKyc = true
        REJECT     // Từ chối
    }
}

