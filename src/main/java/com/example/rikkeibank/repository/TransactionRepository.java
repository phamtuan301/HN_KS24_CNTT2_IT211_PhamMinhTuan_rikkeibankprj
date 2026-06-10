package com.example.rikkeibank.repository;

import com.example.rikkeibank.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Sao kê lịch sử giao dịch — UC-06
     * Dùng phép OR để lấy cả giao dịch gửi (fromAccount) lẫn nhận (toAccount).
     * Service sẽ tự tính DEBIT/CREDIT dựa trên accountId sau khi có kết quả.
     * ORDER BY createdAt DESC = mới nhất lên đầu.
     */
    @Query("""
            SELECT t FROM Transaction t
            WHERE t.fromAccount.id = :accountId
               OR t.toAccount.id = :accountId
            ORDER BY t.createdAt DESC
            """)
    Page<Transaction> findByAccountId(
            @Param("accountId") Long accountId,
            Pageable pageable
    );

    boolean existsByTransactionCode(String transactionCode);
}

