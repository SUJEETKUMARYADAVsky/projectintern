package com.finance.backend.dto.user;

import com.finance.backend.entity.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private UserStatus status;
}
