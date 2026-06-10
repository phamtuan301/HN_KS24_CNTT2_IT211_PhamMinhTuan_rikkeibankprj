package com.example.rikkeibank.repository;

import com.example.rikkeibank.entity.TokenBlackList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TokenBlackListRepository extends JpaRepository<TokenBlackList, Long> {

    boolean existsByAccessToken(String accessToken);

    // Dọn dẹp các token đã hết hạn — có thể gọi bằng @Scheduled
    @Modifying
    @Query("DELETE FROM TokenBlackList t WHERE t.expiryAt < :now")
    void deleteExpiredTokens(LocalDateTime now);
}

