package com.example.rikkeibank.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã giao dịch duy nhất, sinh bằng UUID hoặc timestamp
    @Column(nullable = false, unique = true, length = 50)
    private String transactionCode;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(length = 255)
    private String description;

    // SUCCESS | FAILED | PENDING
    @Builder.Default
    @Column(nullable = false, length = 20)
    private String status = "SUCCESS";

    // Hai FK đều trỏ về bảng accounts
    // fromAccount = bên gửi (DEBIT)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    // toAccount = bên nhận (CREDIT)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

