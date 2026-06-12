package com.example.rikkeibank.service;
import com.example.rikkeibank.dto.request.UserCreateRequest;
import com.example.rikkeibank.dto.request.UserUpdateRequest;
import com.example.rikkeibank.dto.response.UserResponseDto;
import com.example.rikkeibank.entity.Role;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.exception.ResourceNotFoundException;
import com.example.rikkeibank.repository.RoleRepository;
import com.example.rikkeibank.repository.UserRepository;
import com.example.rikkeibank.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    RoleRepository roleRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserServiceImpl userService;

    @Test
    void createUser_success() {

        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("tuan");
        request.setPassword("12345678");
        request.setEmail("tuan@gmail.com");
        request.setRoleName("ROLE_CUSTOMER");

        Role role = Role.builder()
                .id(1L)
                .name("ROLE_CUSTOMER")
                .build();

        User user = User.builder()
                .id(1L)
                .username("tuan")
                .email("tuan@gmail.com")
                .role(role)
                .build();

        when(userRepository.existsByUsername("tuan"))
                .thenReturn(false);

        when(userRepository.existsByEmail("tuan@gmail.com"))
                .thenReturn(false);

        when(roleRepository.findByName("ROLE_CUSTOMER"))
                .thenReturn(Optional.of(role));

        when(passwordEncoder.encode(anyString()))
                .thenReturn("encoded");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        UserResponseDto result =
                userService.createUser(request);

        assertNotNull(result);
        assertEquals("tuan", result.getUsername());
    }

    @Test
    void createUser_duplicateUsername() {

        UserCreateRequest request =
                new UserCreateRequest();

        request.setUsername("tuan");

        when(userRepository.existsByUsername("tuan"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(request)
        );
    }

    @Test
    void getUserById_success() {

        Role role = Role.builder()
                .name("ROLE_CUSTOMER")
                .build();

        User user = User.builder()
                .id(1L)
                .username("tuan")
                .role(role)
                .build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponseDto dto =
                userService.getUserById(1L);

        assertEquals("tuan",
                dto.getUsername());
    }

    @Test
    void getUserById_notFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(1L)
        );
    }

    @Test
    void updateUser_success() {

        Role role = Role.builder()
                .name("ROLE_CUSTOMER")
                .build();

        User user = User.builder()
                .id(1L)
                .username("tuan")
                .email("old@gmail.com")
                .role(role)
                .build();

        UserUpdateRequest request =
                new UserUpdateRequest();

        request.setEmail("new@gmail.com");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        UserResponseDto dto =
                userService.updateUser(1L, request);

        assertNotNull(dto);

        verify(userRepository)
                .save(any(User.class));
    }
}


