package com.example.rikkeibank.controller;

import com.example.rikkeibank.dto.request.TransferRequest;
import com.example.rikkeibank.dto.response.TransactionResponseDto;
import com.example.rikkeibank.security.JwtAuthFilter;
import com.example.rikkeibank.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import(com.example.rikkeibank.config.SecurityConfig.class)
class TransactionControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper mapper;

    @MockitoBean
    TransactionService transactionService;

    @MockitoBean
    JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    UserDetailsService userDetailsService;

    @Test
    void transfer_success() throws Exception {

        TransferRequest request = new TransferRequest();
        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(BigDecimal.valueOf(100000));
        request.setTransactionPin("123456");

        TransactionResponseDto dto =
                TransactionResponseDto.builder()
                        .id(1L)
                        .transactionCode("TXN-001")
                        .build();

        when(transactionService.transfer(any(), any()))
                .thenReturn(dto);

        mockMvc.perform(
                        post("/api/v1/transactions/transfer")
                                .with(user("customer")
                                        .authorities(() -> "ROLE_CUSTOMER"))
                                .contentType(APPLICATION_JSON)
                                .content(mapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void history_success() throws Exception {

        when(transactionService.getTransactionHistory(
                anyLong(),
                anyString(),
                any()))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(
                        get("/api/v1/transactions/1/history")
                                .with(user("customer")
                                        .authorities(() -> "ROLE_CUSTOMER"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void transfer_forbidden_whenNotCustomer() throws Exception {

        mockMvc.perform(
                        post("/api/v1/transactions/transfer")
                                .with(user("staff")
                                        .authorities(() -> "ROLE_STAFF"))
                                .contentType(APPLICATION_JSON)
                                .content("{}")
                )
                .andExpect(status().isForbidden());
    }
}

