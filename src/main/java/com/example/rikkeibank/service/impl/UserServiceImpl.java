package com.example.rikkeibank.service.impl;
import com.example.rikkeibank.dto.request.UserCreateRequest;
import com.example.rikkeibank.dto.request.UserUpdateRequest;
import com.example.rikkeibank.dto.response.UserResponseDto;
import com.example.rikkeibank.entity.Role;
import com.example.rikkeibank.entity.User;
import com.example.rikkeibank.exception.ResourceNotFoundException;
import com.example.rikkeibank.repository.RoleRepository;
import com.example.rikkeibank.repository.UserRepository;
import com.example.rikkeibank.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // -------  FR-05: Tạo user  -------

    @Override
    @Transactional
    public UserResponseDto createUser(UserCreateRequest request) {

        // Kiểm tra trùng username / email
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng: " + request.getEmail());
        }

        // Tìm Role — ném 404 nếu không tồn tại
        Role role = roleRepository.findByName(request.getRoleName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Role không tồn tại: " + request.getRoleName()));

        // Mã hóa password bằng BCrypt trước khi lưu
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .isActive(true)
                .isKyc(false)
                .role(role)
                .build();

        User saved = userRepository.save(user);
        log.info("Tạo user mới thành công: id={}, username={}", saved.getId(), saved.getUsername());

        return toDto(saved);
    }

    // -------  FR-05: Danh sách user có phân trang (JPQL Projection)  -------

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        // Repository tự dùng JPQL Constructor Projection
        // — chỉ SELECT đúng cột cần thiết, không load toàn bộ Entity
        return userRepository.findAllUserDtos(pageable);
    }

    // -------  FR-05: Lấy 1 user  -------

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        User user = findUserOrThrow(id);
        return toDto(user);
    }

    // -------  FR-05: Cập nhật user  -------

    @Override
    @Transactional
    public UserResponseDto updateUser(Long id, UserUpdateRequest request) {
        User user = findUserOrThrow(id);

        // Chỉ cập nhật field nào được truyền (null = giữ nguyên)
        if (request.getEmail() != null) {
            if (!request.getEmail().equals(user.getEmail())
                    && userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Email đã được sử dụng: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }

        User updated = userRepository.save(user);
        log.info("Cập nhật user thành công: id={}", updated.getId());

        return toDto(updated);
    }

    // -------  FR-05: Xóa user  -------

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findUserOrThrow(id);
        userRepository.delete(user);
        log.info("Xóa user thành công: id={}", id);
    }

    // -------  Private helpers  -------

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy user với id: " + id));
    }

    /**
     * Chuyển Entity → DTO thủ công (không dùng ModelMapper
     * để tránh phụ thuộc thư viện và dễ kiểm soát field).
     */
    private UserResponseDto toDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getIsActive(),
                user.getIsKyc(),
                user.getRole().getName(),
                user.getCreatedAt()
        );
    }
}

