package com.edupack.financialcore.Repositories;

import com.edupack.financialcore.Model.CostCenter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CostCenterRepository extends JpaRepository<CostCenter, Long> {

    List<CostCenter> findByDeletedFalseOrderByCodeAsc();

    Optional<CostCenter> findByIdAndDeletedFalse(Long id);

    Optional<CostCenter> findByCodeIgnoreCaseAndDeletedFalse(String code);
}
