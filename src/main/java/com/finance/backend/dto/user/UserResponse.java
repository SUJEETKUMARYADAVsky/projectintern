package com.finance.backend.dto.user;

import com.finance.backend.entity.Role;
import com.finance.backend.entity.UserStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {
    private final Long id;
    private final String name;
    private final String email;
    private final Role role;
    private final UserStatus status;
}
