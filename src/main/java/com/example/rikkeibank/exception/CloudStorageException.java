package com.example.rikkeibank.exception;

/**
 * Lỗi khi upload file lên Cloud (Cloudinary/S3).
 * SRS: "Lỗi kết nối đám mây -> HTTP 503 hoặc 500"
 */
public class CloudStorageException extends RuntimeException {
    public CloudStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}

