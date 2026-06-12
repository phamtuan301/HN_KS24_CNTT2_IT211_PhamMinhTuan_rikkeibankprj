
package com.example.rikkeibank.service;
import com.example.rikkeibank.dto.request.TransferRequest;
import com.example.rikkeibank.dto.response.TransactionResponseDto;
import com.example.rikkeibank.entity.Account;
import com.example.rikkeibank.entity.Transaction;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.repository.AccountRepository;
import com.example.rikkeibank.repository.TransactionRepository;
import com.example.rikkeibank.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    AccountRepository accountRepository;

    @Mock
    TransactionRepository transactionRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    TransactionServiceImpl transactionService;

    @Test
    void transfer_success() {

        User user =
                User.builder()
                        .id(1L)
                        .username("tuan")
                        .build();

        Account from =
                Account.builder()
                        .id(1L)
                        .balance(BigDecimal.valueOf(1000000))
                        .active(true)
                        .transactionPin("encoded")
                        .user(user)
                        .accountNumber("111")
                        .build();

        Account to =
                Account.builder()
                        .id(2L)
                        .balance(BigDecimal.ZERO)
                        .active(true)
                        .accountNumber("222")
                        .build();

        TransferRequest request =
                new TransferRequest();

        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(BigDecimal.valueOf(100000));
        request.setTransactionPin("123456");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(from));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(to));

        when(passwordEncoder.matches(
                "123456",
                "encoded"))
                .thenReturn(true);

        when(transactionRepository.save(any()))
                .thenAnswer(i -> {
                    Transaction tx = i.getArgument(0);
                    tx.setId(1L);
                    return tx;
                });

        TransactionResponseDto result =
                transactionService.transfer(
                        request,
                        "tuan"
                );

        assertNotNull(result);

        verify(transactionRepository)
                .save(any(Transaction.class));
    }

    @Test
    void transfer_sameAccount() {

        TransferRequest request =
                new TransferRequest();

        request.setFromAccountId(1L);
        request.setToAccountId(1L);

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(
                        request,
                        "tuan"
                )
        );
    }

    @Test
    void transfer_wrongPin() {

        User user =
                User.builder()
                        .username("tuan")
                        .build();

        Account from =
                Account.builder()
                        .id(1L)
                        .active(true)
                        .user(user)
                        .transactionPin("encoded")
                        .build();

        Account to =
                Account.builder()
                        .id(2L)
                        .active(true)
                        .build();

        TransferRequest request =
                new TransferRequest();

        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(BigDecimal.valueOf(1000));
        request.setTransactionPin("111111");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(from));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(to));

        when(passwordEncoder.matches(
                "111111",
                "encoded"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(
                        request,
                        "tuan"
                )
        );
    }

    @Test
    void transfer_insufficientBalance() {

        User user =
                User.builder()
                        .username("tuan")
                        .build();

        Account from =
                Account.builder()
                        .id(1L)
                        .active(true)
                        .balance(BigDecimal.valueOf(1000))
                        .transactionPin("encoded")
                        .user(user)
                        .build();

        Account to =
                Account.builder()
                        .id(2L)
                        .active(true)
                        .build();

        TransferRequest request =
                new TransferRequest();

        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(BigDecimal.valueOf(5000));
        request.setTransactionPin("123456");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(from));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(to));

        when(passwordEncoder.matches(
                "123456",
                "encoded"))
                .thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> transactionService.transfer(
                        request,
                        "tuan"
                )
        );
    }

    @Test
    void transfer_accountLocked() {

        User user =
                User.builder()
                        .username("tuan")
                        .build();

        Account from =
                Account.builder()
                        .id(1L)
                        .active(false)
                        .user(user)
                        .build();

        Account to =
                Account.builder()
                        .id(2L)
                        .active(true)
                        .build();

        TransferRequest request =
                new TransferRequest();

        request.setFromAccountId(1L);
        request.setToAccountId(2L);

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(from));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(to));

        assertThrows(
                IllegalStateException.class,
                () -> transactionService.transfer(
                        request,
                        "tuan"
                )
        );
    }
}

