package com.example.rikkeibank.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // -------  Validation (400)  -------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getAllErrors()
                .forEach(error -> {

                    String field =
                            ((FieldError) error).getField();

                    errors.put(
                            field,
                            error.getDefaultMessage()
                    );
                });

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                errors.toString(),
                request.getRequestURI()
        );
    }

    // -------  400: Lỗi nghiệp vụ chung (sai PIN, trùng dữ liệu, sai định dạng file...)  -------

    /**
     * Bắt mọi IllegalArgumentException được ném thủ công trong Service:
     *  - "Username đã tồn tại"
     *  - "Mã PIN giao dịch không chính xác"
     *  - "Sai định dạng file. Chỉ chấp nhận JPEG hoặc PNG"
     *  - "PIN mới và xác nhận PIN không khớp"
     *  ... v.v
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    /**
     * File upload vượt quá giới hạn (5MB theo SRS — application.yml:
     * spring.servlet.multipart.max-file-size)
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSize(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                "Kích thước file vượt quá giới hạn cho phép (5MB)",
                request.getRequestURI()
        );
    }

    // -------  Auth (401)  -------

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                "Sai tên đăng nhập hoặc mật khẩu",
                request.getRequestURI()
        );
    }

    // -------  Tài khoản bị khóa (403)  -------

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabled(
            DisabledException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Forbidden",
                "Tài khoản đã bị khóa",
                request.getRequestURI()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Forbidden",
                ex.getMessage() != null
                        ? ex.getMessage()
                        : "Không đủ quyền truy cập",
                request.getRequestURI()
        );
    }

    // -------  Không tìm thấy resource (404)  -------

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Not Found",
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    // -------  Nghiệp vụ: số dư không đủ (409)  -------

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientBalance(
            InsufficientBalanceException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Conflict",
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    /**
     * Bắt mọi IllegalStateException — dùng cho các tình huống xung đột trạng thái:
     *  - "Tài khoản nguồn đang bị khóa"
     *  - "Hồ sơ eKYC hiện đang ở trạng thái PENDING — không thể nộp lại"
     *  - "Hồ sơ đã được xử lý trước đó với trạng thái: CONFIRM"
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(
            IllegalStateException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Conflict",
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    // -------  503: Lỗi kết nối Cloud Storage  -------

    @ExceptionHandler(CloudStorageException.class)
    public ResponseEntity<ErrorResponse> handleCloudStorage(
            CloudStorageException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service Unavailable",
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    // -------  Lỗi hệ thống bất ngờ (500)  -------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Lỗi hệ thống: " + ex.getMessage(),
                request.getRequestURI()
        );
    }

    // -------  Helper  -------

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String error,
            String message,
            String path) {

        ErrorResponse body =
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .status(status.value())
                        .error(error)
                        .message(message)
                        .path(path)
                        .build();

        return ResponseEntity
                .status(status)
                .body(body);
    }
}