package com.example.rikkeibank.controller;

import com.example.rikkeibank.dto.request.UserCreateRequest;
import com.example.rikkeibank.dto.request.UserUpdateRequest;
import com.example.rikkeibank.dto.response.ApiResponse;
import com.example.rikkeibank.dto.response.UserResponseDto;
import com.example.rikkeibank.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * POST /api/v1/admin/users
     * Tạo user mới — chỉ Admin
     */
    @PostMapping("/admin/users")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(
            @Valid @RequestBody UserCreateRequest request) {

        UserResponseDto dto = userService.createUser(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo user thành công", dto));
    }

    /**
     * GET /api/v1/users?page=0&size=10&sort=createdAt,desc
     * Danh sách user có phân trang — Admin và Staff
     *
     * Ví dụ gọi:
     *   GET /api/v1/users?page=0&size=10
     *   GET /api/v1/users?page=1&size=5&sort=username,asc
     */
    @GetMapping("/users")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_STAFF')")
    public ResponseEntity<ApiResponse<Page<UserResponseDto>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserResponseDto> users = userService.getAllUsers(pageable);

        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách user thành công", users));
    }

    /**
     * GET /api/v1/users/{id}
     * Lấy thông tin 1 user — Admin và Staff
     */
    @GetMapping("/users/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_STAFF')")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserById(@PathVariable Long id) {
        UserResponseDto dto = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin user thành công", dto));
    }

    /**
     * PUT /api/v1/admin/users/{id}
     * Cập nhật user — chỉ Admin
     */
    @PutMapping("/admin/users/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {

        UserResponseDto dto = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật user thành công", dto));
    }

    /**
     * DELETE /api/v1/admin/users/{id}
     * Xóa user — chỉ Admin — trả 204 No Content theo SRS
     */
    @DeleteMapping("/admin/users/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
