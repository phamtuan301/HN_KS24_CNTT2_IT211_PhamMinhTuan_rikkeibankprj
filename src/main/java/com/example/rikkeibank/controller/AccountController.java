package com.example.rikkeibank.controller;

import com.example.rikkeibank.dto.request.AccountCreateRequest;
import com.example.rikkeibank.dto.request.AccountUpdateRequest;
import com.example.rikkeibank.dto.request.ChangePinRequest;
import com.example.rikkeibank.dto.response.AccountResponseDto;
import com.example.rikkeibank.dto.response.ApiResponse;
import com.example.rikkeibank.dto.response.BalanceResponseDto;
import com.example.rikkeibank.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // ===================================================
    //  Admin / Staff — Quản lý tài khoản
    // ===================================================

    /**
     * POST /api/v1/admin/accounts
     * Mở tài khoản ngân hàng cho user — Admin/Staff
     */
    @PostMapping("/admin/accounts")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_STAFF')")
    public ResponseEntity<ApiResponse<AccountResponseDto>> createAccount(
            @Valid @RequestBody AccountCreateRequest request) {

        AccountResponseDto dto = accountService.createAccount(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo tài khoản thành công", dto));
    }

    /**
     * GET /api/v1/admin/accounts/user/{userId}
     * Danh sách tài khoản của 1 user — Admin/Staff
     */
    @GetMapping("/admin/accounts/user/{userId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_STAFF')")
    public ResponseEntity<ApiResponse<List<AccountResponseDto>>> getAccountsByUser(
            @PathVariable Long userId) {

        List<AccountResponseDto> list = accountService.getAccountsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách tài khoản thành công", list));
    }

    /**
     * GET /api/v1/admin/accounts/{accountId}
     * Xem chi tiết 1 tài khoản — Admin/Staff
     */
    @GetMapping("/admin/accounts/{accountId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_STAFF')")
    public ResponseEntity<ApiResponse<AccountResponseDto>> getAccountById(
            @PathVariable Long accountId) {

        AccountResponseDto dto = accountService.getAccountById(accountId);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin tài khoản thành công", dto));
    }

    /**
     * PUT /api/v1/admin/accounts/{accountId}
     * Cập nhật trạng thái tài khoản — Admin/Staff
     */
    @PutMapping("/admin/accounts/{accountId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_STAFF')")
    public ResponseEntity<ApiResponse<AccountResponseDto>> updateAccount(
            @PathVariable Long accountId,
            @Valid @RequestBody AccountUpdateRequest request) {

        AccountResponseDto dto = accountService.updateAccount(accountId, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật tài khoản thành công", dto));
    }

    /**
     * DELETE /api/v1/admin/accounts/{accountId}
     * Xóa tài khoản — chỉ Admin
     */
    @DeleteMapping("/admin/accounts/{accountId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long accountId) {
        accountService.deleteAccount(accountId);
        return ResponseEntity.noContent().build();
    }

    // ===================================================
    //  Customer — Tự quản lý tài khoản của mình
    // ===================================================

    /**
     * GET /api/v1/customer/accounts/{accountId}/balance
     * FR-06: Vấn tin số dư — chỉ chủ tài khoản
     *
     * @AuthenticationPrincipal tự động inject UserDetails
     * của người đang đăng nhập từ SecurityContext.
     */
    @GetMapping("/customer/accounts/{accountId}/balance")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<ApiResponse<BalanceResponseDto>> getBalance(
            @PathVariable Long accountId,
            @AuthenticationPrincipal UserDetails userDetails) {

        BalanceResponseDto dto = accountService.getBalance(accountId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Vấn tin số dư thành công", dto));
    }

    /**
     * PUT /api/v1/customer/accounts/{accountId}/pin
     * FR-10: Đổi mã PIN giao dịch — chỉ chủ tài khoản
     */
    @PutMapping("/customer/accounts/{accountId}/pin")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<ApiResponse<Void>> changePin(
            @PathVariable Long accountId,
            @Valid @RequestBody ChangePinRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        accountService.changePin(accountId, request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Đổi PIN thành công"));
    }
}

