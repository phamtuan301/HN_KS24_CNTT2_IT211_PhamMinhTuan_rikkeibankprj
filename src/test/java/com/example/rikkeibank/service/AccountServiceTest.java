package com.example.rikkeibank.service;

import com.example.rikkeibank.dto.request.AccountCreateRequest;
import com.example.rikkeibank.dto.request.ChangePinRequest;
import com.example.rikkeibank.dto.response.AccountResponseDto;
import com.example.rikkeibank.dto.response.BalanceResponseDto;
import com.example.rikkeibank.entity.Account;
import com.example.rikkeibank.entity.Role;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.exception.ResourceNotFoundException;
import com.example.rikkeibank.repository.AccountRepository;
import com.example.rikkeibank.repository.UserRepository;
import com.example.rikkeibank.service.impl.AccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountServiceImpl accountService;

    private User user;
    private Account account;

    @BeforeEach
    void setup() {

        Role role = Role.builder()
                .id(1L)
                .name("ROLE_CUSTOMER")
                .build();

        user = User.builder()
                .id(1L)
                .username("tuan")
                .role(role)
                .build();

        account = Account.builder()
                .id(1L)
                .accountNumber("190000000001")
                .balance(BigDecimal.valueOf(1000000))
                .currency("VND")
                .active(true)
                .transactionPin("encoded-pin")
                .user(user)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createAccount_success() {

        AccountCreateRequest request =
                new AccountCreateRequest();

        request.setUserId(1L);
        request.setInitialBalance(BigDecimal.valueOf(500000));
        request.setTransactionPin("123456");
        request.setCurrency("VND");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.encode("123456"))
                .thenReturn("encoded-pin");

        when(accountRepository.save(any(Account.class)))
                .thenReturn(account);

        AccountResponseDto result =
                accountService.createAccount(request);

        assertNotNull(result);
        assertEquals("190000000001",
                result.getAccountNumber());

        verify(accountRepository)
                .save(any(Account.class));
    }

    @Test
    void createAccount_userNotFound() {

        AccountCreateRequest request =
                new AccountCreateRequest();

        request.setUserId(999L);

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> accountService.createAccount(request)
        );
    }

    @Test
    void getBalance_success() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        BalanceResponseDto result =
                accountService.getBalance(
                        1L,
                        "tuan"
                );

        assertEquals(
                BigDecimal.valueOf(1000000),
                result.getBalance()
        );
    }

    @Test
    void getBalance_accessDenied() {

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        assertThrows(
                AccessDeniedException.class,
                () -> accountService.getBalance(
                        1L,
                        "admin"
                )
        );
    }

    @Test
    void changePin_success() {

        ChangePinRequest request =
                new ChangePinRequest();

        request.setCurrentPin("123456");
        request.setNewPin("654321");
        request.setConfirmNewPin("654321");

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(account));

        when(passwordEncoder.matches(
                "123456",
                "encoded-pin"))
                .thenReturn(true);

        when(passwordEncoder.matches(
                "654321",
                "encoded-pin"))
                .thenReturn(false);

        when(passwordEncoder.encode("654321"))
                .thenReturn("new-pin");

        accountService.changePin(
                1L,
                request,
                "tuan"
        );

        verify(accountRepository)
                .save(account);
    }
}
