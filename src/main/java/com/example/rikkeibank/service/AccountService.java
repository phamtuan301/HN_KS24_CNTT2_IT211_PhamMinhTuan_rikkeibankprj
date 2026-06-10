package com.example.rikkeibank.service;

import com.example.rikkeibank.dto.request.AccountCreateRequest;
import com.example.rikkeibank.dto.request.AccountUpdateRequest;
import com.example.rikkeibank.dto.request.ChangePinRequest;
import com.example.rikkeibank.dto.response.AccountResponseDto;
import com.example.rikkeibank.dto.response.BalanceResponseDto;

import java.util.List;

public interface AccountService {

    // FR-05: Tạo tài khoản mới cho user (Admin/Staff)
    AccountResponseDto createAccount(AccountCreateRequest request);

    // FR-05: Danh sách tài khoản của 1 user (Admin/Staff)
    List<AccountResponseDto> getAccountsByUserId(Long userId);

    // FR-05: Lấy thông tin 1 tài khoản (Admin/Staff)
    AccountResponseDto getAccountById(Long accountId);

    // FR-05: Cập nhật trạng thái tài khoản (Admin/Staff)
    AccountResponseDto updateAccount(Long accountId, AccountUpdateRequest request);

    // FR-05: Xóa tài khoản (Admin)
    void deleteAccount(Long accountId);

    // FR-06: Vấn tin số dư (Customer — chỉ chủ tài khoản)
    BalanceResponseDto getBalance(Long accountId, String currentUsername);

    // FR-10: Đổi mã PIN giao dịch (Customer — chỉ chủ tài khoản)
    void changePin(Long accountId, ChangePinRequest request, String currentUsername);
}

