package com.finance.backend.repository;

import com.finance.backend.entity.FinancialRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long>, JpaSpecificationExecutor<FinancialRecord> {

    @Query("select fr.type, coalesce(sum(fr.amount), 0) from FinancialRecord fr group by fr.type")
    List<Object[]> sumAmountByType();

    @Query("select fr.category, coalesce(sum(fr.amount), 0) from FinancialRecord fr group by fr.category order by coalesce(sum(fr.amount), 0) desc")
    List<Object[]> sumAmountByCategory();

    @Query("select year(fr.date), month(fr.date), " +
            "coalesce(sum(case when fr.type = com.finance.backend.entity.RecordType.INCOME then fr.amount else 0 end), 0), " +
            "coalesce(sum(case when fr.type = com.finance.backend.entity.RecordType.EXPENSE then fr.amount else 0 end), 0) " +
            "from FinancialRecord fr group by year(fr.date), month(fr.date) order by year(fr.date), month(fr.date)")
    List<Object[]> monthlyTrends();

    List<FinancialRecord> findTop5ByOrderByDateDescIdDesc();
}
