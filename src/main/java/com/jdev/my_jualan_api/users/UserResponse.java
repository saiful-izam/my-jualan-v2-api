package com.jdev.my_jualan_api.users;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String displayName,
        String role,
        String status,
        boolean mustChangePassword,
        LocalDateTime temporaryPasswordExpiresAt,
        LocalDateTime createdAt
) {
    public static UserResponse from(User u) {
        return new UserResponse(
                u.getId(),
                u.getUsername(),
                u.getDisplayName(),
                u.getRole().name(),
                u.getStatus().name(),
                u.isMustChangePassword(),
                u.getTemporaryPasswordExpiresAt(),
                u.getCreatedAt());
    }
}
