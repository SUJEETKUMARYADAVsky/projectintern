package com.finance.backend.dto.user;

import com.finance.backend.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignRoleRequest {

    @NotNull(message = "Role is required")
    private Role role;
}
