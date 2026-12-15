package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.FiscalYear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FiscalYearRepository extends JpaRepository<FiscalYear, Long> {

    Optional<FiscalYear> findFirstByStatus(String status);

    long countByStatus(String status);

    List<FiscalYear> findByDeletedFalseOrderByStartDateDesc();

    Optional<FiscalYear> findByIdAndDeletedFalse(Long id);

    Optional<FiscalYear> findByYearNameIgnoreCaseAndDeletedFalse(String yearName);

    List<FiscalYear> findByStatusAndDeletedFalse(String status);
}
