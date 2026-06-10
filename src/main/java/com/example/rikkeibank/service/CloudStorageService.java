package com.example.rikkeibank.service;
import org.springframework.web.multipart.MultipartFile;

public interface CloudStorageService {

    String uploadFile(MultipartFile file);

    void deleteFile(String imageUrl);
}
