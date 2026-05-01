package com.jdev.my_jualan_api.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CreateUserRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank String displayName,
        @NotNull User.Role role,
        @NotBlank String temporaryPassword,
        @NotNull LocalDateTime temporaryPasswordExpiresAt
) {}
