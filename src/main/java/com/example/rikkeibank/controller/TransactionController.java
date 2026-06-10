package com.example.rikkeibank.controller;

import com.example.rikkeibank.dto.request.TransferRequest;
import com.example.rikkeibank.dto.response.ApiResponse;
import com.example.rikkeibank.dto.response.TransactionResponseDto;
import com.example.rikkeibank.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * POST /api/v1/transactions/transfer
     * FR-07 / UC-04: Chuyển tiền — chỉ CUSTOMER
     *
     * Body: { fromAccountId, toAccountId, amount, description, transactionPin }
     *
     * Luồng đầy đủ:
     *   JwtAuthFilter xác thực token
     *   → @PreAuthorize kiểm tra role
     *   → Controller gọi Service
     *   → Service thực hiện @Transactional + PessimisticLock
     *   → AOP @AfterReturning / @AfterThrowing ghi Audit Log
     *   → Trả về 200 OK
     */
    @PostMapping("/transfer")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<ApiResponse<TransactionResponseDto>> transfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        TransactionResponseDto dto =
                transactionService.transfer(request, userDetails.getUsername());

        return ResponseEntity.ok(ApiResponse.success("Chuyển tiền thành công", dto));
    }

    /**
     * GET /api/v1/transactions/{accountId}/history?page=0&size=10
     * FR-08 / UC-06: Sao kê lịch sử giao dịch — chỉ CUSTOMER (chủ tài khoản)
     *
     * Response: Page<TransactionResponseDto> mỗi item có transactionType DEBIT | CREDIT
     * Mặc định sắp xếp theo thời gian mới nhất (createdAt desc)
     */
    @GetMapping("/{accountId}/history")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<ApiResponse<Page<TransactionResponseDto>>> getHistory(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails) {

        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());

        Page<TransactionResponseDto> history =
                transactionService.getTransactionHistory(
                        accountId, userDetails.getUsername(), pageable);

        return ResponseEntity.ok(ApiResponse.success("Lấy sao kê thành công", history));
    }
}

