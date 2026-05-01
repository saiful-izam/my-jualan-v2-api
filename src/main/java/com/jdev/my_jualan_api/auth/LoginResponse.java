package com.jdev.my_jualan_api.auth;

import com.jdev.my_jualan_api.users.UserResponse;

public record LoginResponse(
        UserResponse user,
        String token,
        boolean mustChangePassword
) {}
