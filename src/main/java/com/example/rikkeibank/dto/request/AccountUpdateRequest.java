package com.example.rikkeibank.dto.request;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountUpdateRequest {

    // Chỉ Admin/Staff được đổi trạng thái active
    // null = không thay đổi
    private Boolean active;
}

