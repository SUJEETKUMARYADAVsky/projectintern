package com.finance.backend.service;

import com.finance.backend.dto.dashboard.CategoryTotalResponse;
import com.finance.backend.dto.dashboard.MonthlyTrendResponse;
import com.finance.backend.dto.dashboard.SummaryResponse;
import com.finance.backend.dto.record.FinancialRecordResponse;
import com.finance.backend.entity.RecordType;
import com.finance.backend.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository financialRecordRepository;
    private final FinancialRecordService financialRecordService;

    @Transactional(readOnly = true)
    public SummaryResponse getSummary() {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (Object[] row : financialRecordRepository.sumAmountByType()) {
            RecordType type = (RecordType) row[0];
            BigDecimal total = (BigDecimal) row[1];
            if (type == RecordType.INCOME) {
                income = total;
            } else if (type == RecordType.EXPENSE) {
                expense = total;
            }
        }

        return SummaryResponse.builder()
                .totalIncome(income)
                .totalExpense(expense)
                .netBalance(income.subtract(expense))
                .build();
    }

    @Transactional(readOnly = true)
    public List<CategoryTotalResponse> getCategoryTotals() {
        return financialRecordRepository.sumAmountByCategory().stream()
                .map(row -> CategoryTotalResponse.builder()
                        .category((String) row[0])
                        .total((BigDecimal) row[1])
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MonthlyTrendResponse> getMonthlyTrends() {
        return financialRecordRepository.monthlyTrends().stream()
                .map(row -> MonthlyTrendResponse.builder()
                        .year((Integer) row[0])
                        .month((Integer) row[1])
                        .totalIncome((BigDecimal) row[2])
                        .totalExpense((BigDecimal) row[3])
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FinancialRecordResponse> getRecentTransactions() {
        return financialRecordService.getRecentRecords();
    }
}
