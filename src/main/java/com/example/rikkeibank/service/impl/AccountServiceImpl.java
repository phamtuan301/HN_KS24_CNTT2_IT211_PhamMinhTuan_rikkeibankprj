package com.example.rikkeibank.service.impl;

import com.example.rikkeibank.dto.request.AccountCreateRequest;
import com.example.rikkeibank.dto.request.AccountUpdateRequest;
import com.example.rikkeibank.dto.request.ChangePinRequest;
import com.example.rikkeibank.dto.response.AccountResponseDto;
import com.example.rikkeibank.dto.response.BalanceResponseDto;
import com.example.rikkeibank.entity.Account;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.exception.ResourceNotFoundException;
import com.example.rikkeibank.repository.AccountRepository;
import com.example.rikkeibank.repository.UserRepository;
import com.example.rikkeibank.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // -------  Tạo tài khoản  -------

    @Override
    @Transactional
    public AccountResponseDto createAccount(AccountCreateRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy user với id: " + request.getUserId()));

        // Sinh số tài khoản 12 chữ số duy nhất
        String accountNumber = generateUniqueAccountNumber();

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .balance(request.getInitialBalance())
                .currency(request.getCurrency())
                // Mã hóa PIN trước khi lưu — giống password
                .transactionPin(passwordEncoder.encode(request.getTransactionPin()))
                .active(true)
                .user(user)
                .build();

        Account saved = accountRepository.save(account);
        log.info("Tạo tài khoản thành công: accountNumber={}, userId={}",
                saved.getAccountNumber(), user.getId());

        return toDto(saved);
    }

    // -------  Danh sách tài khoản theo user  -------

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponseDto> getAccountsByUserId(Long userId) {
        // Xác nhận user tồn tại trước
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Không tìm thấy user với id: " + userId);
        }
        return accountRepository.findByUserId(userId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // -------  Lấy 1 tài khoản  -------

    @Override
    @Transactional(readOnly = true)
    public AccountResponseDto getAccountById(Long accountId) {
        Account account = findAccountOrThrow(accountId);
        return toDto(account);
    }

    // -------  Cập nhật tài khoản  -------

    @Override
    @Transactional
    public AccountResponseDto updateAccount(Long accountId, AccountUpdateRequest request) {
        Account account = findAccountOrThrow(accountId);

        if (request.getActive() != null) {
            account.setActive(request.getActive());
        }

        Account updated = accountRepository.save(account);
        log.info("Cập nhật tài khoản: id={}, active={}", updated.getId(), updated.getActive());

        return toDto(updated);
    }

    // -------  Xóa tài khoản  -------

    @Override
    @Transactional
    public void deleteAccount(Long accountId) {
        Account account = findAccountOrThrow(accountId);
        accountRepository.delete(account);
        log.info("Xóa tài khoản: id={}", accountId);
    }

    // -------  FR-06: Vấn tin số dư — kiểm tra ownership  -------

    @Override
    @Transactional(readOnly = true)
    public BalanceResponseDto getBalance(Long accountId, String currentUsername) {
        Account account = findAccountOrThrow(accountId);

        // Ownership check: chỉ chủ tài khoản mới được xem số dư
        verifyOwnership(account, currentUsername);

        return BalanceResponseDto.builder()
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .queriedAt(LocalDateTime.now())
                .build();
    }

    // -------  FR-10: Đổi PIN  -------

    @Override
    @Transactional
    public void changePin(Long accountId, ChangePinRequest request, String currentUsername) {
        Account account = findAccountOrThrow(accountId);

        // Ownership check
        verifyOwnership(account, currentUsername);

        // Kiểm tra PIN mới và xác nhận PIN phải giống nhau
        if (!request.getNewPin().equals(request.getConfirmNewPin())) {
            throw new IllegalArgumentException("PIN mới và xác nhận PIN không khớp");
        }

        // Xác minh PIN hiện tại
        if (!passwordEncoder.matches(request.getCurrentPin(), account.getTransactionPin())) {
            throw new IllegalArgumentException("PIN hiện tại không chính xác");
        }

        // Không cho đặt PIN mới giống PIN cũ
        if (passwordEncoder.matches(request.getNewPin(), account.getTransactionPin())) {
            throw new IllegalArgumentException("PIN mới không được trùng PIN hiện tại");
        }

        account.setTransactionPin(passwordEncoder.encode(request.getNewPin()));
        accountRepository.save(account);
        log.info("Đổi PIN thành công: accountId={}", accountId);
    }

    // -------  Private helpers  -------

    private Account findAccountOrThrow(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy tài khoản với id: " + accountId));
    }

    /**
     * Kiểm tra quyền sở hữu tài khoản.
     * Nếu username của tài khoản khác với người đang đăng nhập → 403.
     */
    private void verifyOwnership(Account account, String currentUsername) {
        if (!account.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException("Bạn không có quyền truy cập tài khoản này");
        }
    }

    /**
     * Sinh số tài khoản 12 chữ số ngẫu nhiên, đảm bảo không trùng trong DB.
     */
    private String generateUniqueAccountNumber() {
        Random random = new Random();
        String accountNumber;
        do {
            // Bắt đầu bằng "19" (prefix Rikkei Bank) + 10 chữ số ngẫu nhiên
            accountNumber = "19" + String.format("%010d", (long) (random.nextDouble() * 10_000_000_000L));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private AccountResponseDto toDto(Account account) {
        return AccountResponseDto.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .active(account.getActive())
                .userId(account.getUser().getId())
                .username(account.getUser().getUsername())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}

