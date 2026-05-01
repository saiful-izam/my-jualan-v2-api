package com.jdev.my_jualan_api.users;

import com.jdev.my_jualan_api.common.exception.BusinessException;
import com.jdev.my_jualan_api.common.exception.ResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    public UserResponse findById(Long id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("Username already exists: " + request.username());
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.temporaryPassword()));
        user.setDisplayName(request.displayName());
        user.setRole(request.role());
        user.setStatus(User.UserStatus.ACTIVE);
        user.setMustChangePassword(true);
        user.setTemporaryPasswordExpiresAt(request.temporaryPasswordExpiresAt());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        if (request.displayName() != null) user.setDisplayName(request.displayName());
        if (request.role() != null) user.setRole(request.role());
        if (request.status() != null) {
            user.setStatus(request.status());
            user.setActive(request.status() == User.UserStatus.ACTIVE);
        }
        return UserResponse.from(userRepository.save(user));
    }

    public User getEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    @Transactional
    public User clearMustChangePassword(User user) {
        user.setMustChangePassword(false);
        user.setTemporaryPasswordExpiresAt(null);
        return userRepository.save(user);
    }
}
