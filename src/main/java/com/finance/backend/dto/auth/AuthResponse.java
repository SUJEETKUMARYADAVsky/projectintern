package com.finance.backend.dto.auth;

import com.finance.backend.entity.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {
    private final String token;
    private final String tokenType;
    private final Long userId;
    private final String name;
    private final String email;
    private final Role role;
}
