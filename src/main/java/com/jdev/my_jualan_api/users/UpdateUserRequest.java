package com.jdev.my_jualan_api.users;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(
        String displayName,
        User.Role role,
        User.UserStatus status
) {}
