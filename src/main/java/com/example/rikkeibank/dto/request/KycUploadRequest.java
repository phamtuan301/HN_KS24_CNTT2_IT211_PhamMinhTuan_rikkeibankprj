package com.example.rikkeibank.dto.request;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class KycUploadRequest {

    @NotBlank(message = "ID number is required")
    private String idNumber;

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String dob;

    private String sex;

    private String address;

    private MultipartFile idCardFront;
}
