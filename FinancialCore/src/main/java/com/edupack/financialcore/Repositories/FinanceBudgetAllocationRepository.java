package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.FinanceBudgetAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FinanceBudgetAllocationRepository extends JpaRepository<FinanceBudgetAllocation, Long> {

    List<FinanceBudgetAllocation> findByBudgetIdAndDeletedFalseOrderByUnitTypeAscUnitNameAsc(Long budgetId);

    void deleteByBudgetId(Long budgetId);
}
