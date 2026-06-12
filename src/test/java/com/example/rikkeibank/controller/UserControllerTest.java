package com.example.rikkeibank.controller;

import com.example.rikkeibank.dto.response.UserResponseDto;
import com.example.rikkeibank.security.JwtAuthFilter;
import com.example.rikkeibank.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(com.example.rikkeibank.config.SecurityConfig.class)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper mapper;

    @MockitoBean
    UserService userService;

    @MockitoBean
    JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    UserDetailsService userDetailsService;

    @Test
    void getAllUsers_success() throws Exception {

        UserResponseDto dto =
                new UserResponseDto(
                        1L,
                        "admin",
                        "admin@gmail.com",
                        "0988888888",
                        true,
                        false,
                        "ROLE_ADMIN",
                        LocalDateTime.now()
                );

        when(userService.getAllUsers(any()))
                .thenReturn(new PageImpl<>(List.of(dto)));

        mockMvc.perform(
                        get("/api/v1/users")
                                .with(user("admin")
                                        .authorities(() -> "ROLE_ADMIN"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void getUserById_success() throws Exception {

        UserResponseDto dto =
                new UserResponseDto(
                        1L,
                        "admin",
                        "admin@gmail.com",
                        "0988888888",
                        true,
                        false,
                        "ROLE_ADMIN",
                        LocalDateTime.now()
                );

        when(userService.getUserById(1L))
                .thenReturn(dto);

        mockMvc.perform(
                        get("/api/v1/users/1")
                                .with(user("staff")
                                        .authorities(() -> "ROLE_STAFF"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void deleteUser_success() throws Exception {

        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(
                        delete("/api/v1/admin/users/1")
                                .with(user("admin")
                                        .authorities(() -> "ROLE_ADMIN"))
                )
                .andExpect(status().isNoContent());
    }


}

