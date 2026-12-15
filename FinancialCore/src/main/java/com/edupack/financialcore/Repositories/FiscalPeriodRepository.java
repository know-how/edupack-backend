package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.FiscalPeriod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FiscalPeriodRepository extends JpaRepository<FiscalPeriod, Long> {

    List<FiscalPeriod> findByDeletedFalseOrderByStartDateDesc();

    List<FiscalPeriod> findByFiscalYearIdAndDeletedFalseOrderByStartDateAsc(Long fiscalYearId);

    Optional<FiscalPeriod> findByIdAndDeletedFalse(Long id);
}
