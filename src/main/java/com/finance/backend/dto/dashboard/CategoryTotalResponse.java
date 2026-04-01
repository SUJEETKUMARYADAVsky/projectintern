package com.finance.backend.dto.dashboard;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class CategoryTotalResponse {
    private final String category;
    private final BigDecimal total;
}
