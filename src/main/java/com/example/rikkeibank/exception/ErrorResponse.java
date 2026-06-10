package com.example.rikkeibank.exception;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Format lỗi chuẩn SRS:
 * { "timestamp": "...", "status": 400, "error": "Bad Request",
 *   "message": "...", "path": "/api/v1/users" }
 */
@Getter
@Builder
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}

