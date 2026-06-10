package com.example.rikkeibank.service;

import com.example.rikkeibank.dto.request.TransferRequest;
import com.example.rikkeibank.dto.response.TransactionResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionService {

    /**
     * UC-04: Chuyển tiền — AOP sẽ bắt method này để ghi Audit Log
     * @Transactional + Pessimistic Lock đảm bảo ACID
     */
    TransactionResponseDto transfer(TransferRequest request, String currentUsername);

    /**
     * UC-06: Sao kê lịch sử — OR query, tự tính DEBIT/CREDIT
     */
    Page<TransactionResponseDto> getTransactionHistory(
            Long accountId, String currentUsername, Pageable pageable);
}

