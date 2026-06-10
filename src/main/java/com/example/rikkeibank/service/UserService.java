package com.example.rikkeibank.service;

import com.example.rikkeibank.dto.request.UserCreateRequest;
import com.example.rikkeibank.dto.request.UserUpdateRequest;
import com.example.rikkeibank.dto.response.UserResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    // FR-05: Tạo user mới (Admin)
    UserResponseDto createUser(UserCreateRequest request);

    // FR-05: Lấy danh sách user có phân trang — JPQL Projection (Admin, Staff)
    Page<UserResponseDto> getAllUsers(Pageable pageable);

    // FR-05: Lấy thông tin 1 user (Admin, Staff)
    UserResponseDto getUserById(Long id);

    // FR-05: Cập nhật thông tin user (Admin)
    UserResponseDto updateUser(Long id, UserUpdateRequest request);

    // FR-05: Xóa user (Admin)
    void deleteUser(Long id);
}

