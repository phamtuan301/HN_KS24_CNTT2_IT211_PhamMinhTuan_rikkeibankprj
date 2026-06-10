package com.example.rikkeibank.repository;

import com.example.rikkeibank.dto.response.UserResponseDto;
import com.example.rikkeibank.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /**
     * JPQL Constructor Projection — quan trọng (UC-02)
     * Chỉ SELECT đúng các cột cần thiết, KHÔNG load toàn bộ Entity vào RAM.
     * Cú pháp: new <đường dẫn class DTO>(<các field>)
     */
    @Query("""
            SELECT new com.example.rikkeibank.dto.response.UserResponseDto(
                u.id, u.username, u.email, u.phoneNumber,
                u.isActive, u.isKyc, u.role.name, u.createdAt
            )
            FROM User u
            """)
    Page<UserResponseDto> findAllUserDtos(Pageable pageable);
}

