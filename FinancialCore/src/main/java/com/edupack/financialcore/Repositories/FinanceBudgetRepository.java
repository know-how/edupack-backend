package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.FinanceBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FinanceBudgetRepository extends JpaRepository<FinanceBudget, Long> {

    List<FinanceBudget> findByDeletedFalseOrderByCreatedDateDesc();

    Optional<FinanceBudget> findByIdAndDeletedFalse(Long id);

    List<FinanceBudget> findByDeletedFalseAndBudgetTypeOrderByCreatedDateDesc(String budgetType);

    List<FinanceBudget> findByDeletedFalseAndFiscalYearIdOrderByCreatedDateDesc(Long fiscalYearId);
}
