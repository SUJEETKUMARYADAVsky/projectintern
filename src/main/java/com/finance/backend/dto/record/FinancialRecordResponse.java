package com.finance.backend.dto.record;

import com.finance.backend.entity.RecordType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class FinancialRecordResponse {
    private final Long id;
    private final BigDecimal amount;
    private final RecordType type;
    private final String category;
    private final LocalDate date;
    private final String description;
    private final Long userId;
    private final String userName;
}
