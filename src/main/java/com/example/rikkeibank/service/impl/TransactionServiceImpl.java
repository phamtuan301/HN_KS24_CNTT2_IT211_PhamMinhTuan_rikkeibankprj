package com.example.rikkeibank.service.impl;
import com.example.rikkeibank.dto.request.TransferRequest;
import com.example.rikkeibank.dto.response.TransactionResponseDto;
import com.example.rikkeibank.entity.Account;
import com.example.rikkeibank.entity.Transaction;
import com.example.rikkeibank.exception.InsufficientBalanceException;
import com.example.rikkeibank.exception.ResourceNotFoundException;
import com.example.rikkeibank.repository.AccountRepository;
import com.example.rikkeibank.repository.TransactionRepository;
import com.example.rikkeibank.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository     accountRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder       passwordEncoder;

    /**
     * UC-04: Chuyển tiền
     *
     * @Transactional(REPEATABLE_READ): đảm bảo ACID toàn bộ luồng.
     * Nếu bất kỳ bước nào ném exception → DB tự rollback.
     *
     * AOP LoggingAspect sẽ bắt method này:
     *   @AfterReturning  → ghi [AUDIT] log thành công
     *   @AfterThrowing   → ghi [AUDIT-FAIL] log thất bại
     * (hoàn toàn độc lập — không có dòng nào ở đây gọi Logger của AOP)
     */
    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public TransactionResponseDto transfer(TransferRequest request, String currentUsername) {

        // Bước 1: Không cho chuyển tiền vòng
        if (request.getFromAccountId().equals(request.getToAccountId())) {
            throw new IllegalArgumentException("Không thể chuyển tiền vào chính tài khoản nguồn");
        }

        // Bước 2 & 3: Pessimistic Write Lock — lock cả 2 tài khoản theo thứ tự ID tăng dần
        // (lock theo thứ tự cố định tránh deadlock khi 2 request chuyển ngược chiều nhau)
        Long firstId  = Math.min(request.getFromAccountId(), request.getToAccountId());
        Long secondId = Math.max(request.getFromAccountId(), request.getToAccountId());

        Account firstLocked  = accountRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản không tồn tại: " + firstId));
        Account secondLocked = accountRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản không tồn tại: " + secondId));

        Account fromAccount = firstId.equals(request.getFromAccountId()) ? firstLocked  : secondLocked;
        Account toAccount   = firstId.equals(request.getToAccountId())   ? firstLocked  : secondLocked;

        // Bước 4: Kiểm tra quyền sở hữu tài khoản nguồn
        if (!fromAccount.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException("Bạn không có quyền giao dịch từ tài khoản này");
        }

        // Bước 5: Kiểm tra trạng thái tài khoản
        if (!fromAccount.getActive()) {
            throw new IllegalStateException("Tài khoản nguồn đang bị khóa");
        }
        if (!toAccount.getActive()) {
            throw new IllegalStateException("Tài khoản đích đang bị khóa");
        }

        // Bước 6: Xác minh PIN giao dịch
        if (!passwordEncoder.matches(request.getTransactionPin(), fromAccount.getTransactionPin())) {
            throw new IllegalArgumentException("Mã PIN giao dịch không chính xác");
        }

        // Bước 7: Kiểm tra số dư — dùng compareTo với BigDecimal
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException(
                    "Số dư không đủ. Hiện có: " + fromAccount.getBalance()
                            + " | Cần chuyển: " + request.getAmount());
        }

        // Bước 8: Trừ / Cộng tiền
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // Bước 9: Tạo bản ghi Transaction
        String code = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        Transaction transaction = Transaction.builder()
                .transactionCode(code)
                .amount(request.getAmount())
                .description(request.getDescription() != null
                        ? request.getDescription()
                        : "Chuyen tien " + fromAccount.getAccountNumber()
                          + " -> " + toAccount.getAccountNumber())
                .status("SUCCESS")
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .build();

        Transaction saved = transactionRepository.save(transaction);

        log.info("[TRANSFER] STK {} chuyen {} {} sang STK {}",
                fromAccount.getAccountNumber(), request.getAmount(),
                fromAccount.getCurrency(), toAccount.getAccountNumber());

        // AOP sẽ bắt RETURN VALUE này để ghi Audit Log
        return toDto(saved, fromAccount.getUser().getId());
    }

    // -------  UC-06: Sao kê lịch sử  -------

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponseDto> getTransactionHistory(
            Long accountId, String currentUsername, Pageable pageable) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tài khoản không tồn tại: " + accountId));

        if (!account.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException("Bạn không có quyền xem sao kê tài khoản này");
        }

        // findByAccountId dùng JPQL OR để lấy cả giao dịch gửi + nhận
        return transactionRepository
                .findByAccountId(accountId, pageable)
                .map(txn -> toDto(txn, account.getUser().getId()));
    }

    // -------  Private helper  -------

    /**
     * Entity → DTO.
     * Tính DEBIT (tiền ra) / CREDIT (tiền vào) dựa trên viewerUserId.
     */
    private TransactionResponseDto toDto(Transaction txn, Long viewerUserId) {
        boolean isDebit = txn.getFromAccount() != null
                && txn.getFromAccount().getUser().getId().equals(viewerUserId);

        return TransactionResponseDto.builder()
                .id(txn.getId())
                .transactionCode(txn.getTransactionCode())
                .amount(txn.getAmount())
                .description(txn.getDescription())
                .status(txn.getStatus())
                .fromAccountNumber(txn.getFromAccount() != null
                        ? txn.getFromAccount().getAccountNumber() : null)
                .toAccountNumber(txn.getToAccount() != null
                        ? txn.getToAccount().getAccountNumber() : null)
                .transactionType(isDebit ? "DEBIT" : "CREDIT")
                .createdAt(txn.getCreatedAt())
                .build();
    }
}

