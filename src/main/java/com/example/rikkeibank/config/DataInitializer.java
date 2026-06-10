package com.example.rikkeibank.config;

import com.example.rikkeibank.entity.Role;
import com.example.rikkeibank.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Tự động tạo các Role mặc định khi ứng dụng khởi động lần đầu.
 * CommandLineRunner chạy sau khi Spring context đã sẵn sàng.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        seedRole("ROLE_ADMIN", "Quản trị viên hệ thống");
        seedRole("ROLE_STAFF", "Giao dịch viên");
        seedRole("ROLE_CUSTOMER", "Khách hàng");
    }

    private void seedRole(String name, String description) {
        if (!roleRepository.existsByName(name)) {
            roleRepository.save(Role.builder()
                    .name(name)
                    .description(description)
                    .build());
            log.info("Đã khởi tạo role: {}", name);
        }
    }
}

