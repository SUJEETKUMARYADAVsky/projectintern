package com.finance.backend.util;

import com.finance.backend.dto.record.FinancialRecordResponse;
import com.finance.backend.dto.user.UserResponse;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.User;

public final class MapperUtil {

    private MapperUtil() {
    }

    public static UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }

    public static FinancialRecordResponse toFinancialRecordResponse(FinancialRecord record) {
        return FinancialRecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .description(record.getDescription())
                .userId(record.getUser().getId())
                .userName(record.getUser().getName())
                .build();
    }
}
