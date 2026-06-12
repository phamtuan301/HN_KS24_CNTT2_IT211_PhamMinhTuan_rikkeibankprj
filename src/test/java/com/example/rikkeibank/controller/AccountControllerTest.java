package com.example.rikkeibank.controller;

import com.example.rikkeibank.dto.request.AccountCreateRequest;
import com.example.rikkeibank.dto.response.AccountResponseDto;
import com.example.rikkeibank.security.JwtAuthFilter;
import com.example.rikkeibank.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import static org.springframework.http.MediaType.APPLICATION_JSON;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(com.example.rikkeibank.config.SecurityConfig.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void createAccount_success() throws Exception {

        AccountCreateRequest request = new AccountCreateRequest();
        request.setUserId(1L);
        request.setInitialBalance(BigDecimal.valueOf(100000));
        request.setTransactionPin("123456");

        AccountResponseDto response =
                AccountResponseDto.builder()
                        .id(1L)
                        .accountNumber("190000000001")
                        .build();

        when(accountService.createAccount(any()))
                .thenReturn(response);

        mockMvc.perform(
                        post("/api/v1/admin/accounts")
                                .with(user("admin")
                                        .authorities(() -> "ROLE_ADMIN"))
                                .contentType(APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void getAccountById_success() throws Exception {

        AccountResponseDto response =
                AccountResponseDto.builder()
                        .id(1L)
                        .accountNumber("190000000001")
                        .build();

        when(accountService.getAccountById(1L))
                .thenReturn(response);

        mockMvc.perform(
                        get("/api/v1/admin/accounts/1")
                                .with(user("staff")
                                        .authorities(() -> "ROLE_STAFF"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void getAccountsByUser_success() throws Exception {

        when(accountService.getAccountsByUserId(1L))
                .thenReturn(List.of());

        mockMvc.perform(
                        get("/api/v1/admin/accounts/user/1")
                                .with(user("staff")
                                        .authorities(() -> "ROLE_STAFF"))
                )
                .andExpect(status().isOk());
    }

    @Test
    void deleteAccount_success() throws Exception {

        doNothing()
                .when(accountService)
                .deleteAccount(1L);

        mockMvc.perform(
                        delete("/api/v1/admin/accounts/1")
                                .with(user("admin")
                                        .authorities(() -> "ROLE_ADMIN"))
                )
                .andExpect(status().isNoContent());
    }

    @Test
    void accessDenied_whenCustomerCallAdminApi() throws Exception {

        mockMvc.perform(
                        get("/api/v1/admin/accounts/1")
                                .with(user("customer")
                                        .authorities(() -> "ROLE_CUSTOMER"))
                )
                .andExpect(status().isForbidden());
    }
}