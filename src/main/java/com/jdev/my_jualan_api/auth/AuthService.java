package com.jdev.my_jualan_api.auth;

import com.jdev.my_jualan_api.common.exception.BusinessException;
import com.jdev.my_jualan_api.users.User;
import com.jdev.my_jualan_api.users.UserRepository;
import com.jdev.my_jualan_api.users.UserResponse;
import com.jdev.my_jualan_api.users.UserService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider,
                       UserService userService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userService = userService;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .filter(User::isActive)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        // Reject login if temporary password is expired (only when mustChangePassword is still set)
        if (user.isMustChangePassword() && user.getTemporaryPasswordExpiresAt() != null
                && LocalDateTime.now().isAfter(user.getTemporaryPasswordExpiresAt())) {
            throw new BusinessException("Temporary password has expired. Please contact an administrator.");
        }

        String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole().name());
        UserResponse userResponse = UserResponse.from(user);
        return new LoginResponse(userResponse, token, user.isMustChangePassword());
    }

    @Transactional
    public ChangePasswordResponse changePassword(ChangePasswordRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException("Current password is incorrect.");
        }

        if (!request.newPassword().equals(request.confirmNewPassword())) {
            throw new BusinessException("New password and confirmation do not match.");
        }

        // Check temporary password hasn't expired before allowing completion
        if (user.isMustChangePassword() && user.getTemporaryPasswordExpiresAt() != null
                && LocalDateTime.now().isAfter(user.getTemporaryPasswordExpiresAt())) {
            throw new BusinessException("Temporary password has expired. Please contact an administrator.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        User updated = userService.clearMustChangePassword(user);
        return new ChangePasswordResponse(UserResponse.from(updated));
    }
}
