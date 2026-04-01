package com.finance.backend.dto.dashboard;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class MonthlyTrendResponse {
    private final int year;
    private final int month;
    private final BigDecimal totalIncome;
    private final BigDecimal totalExpense;
}
