package com.edupack.workspace.repositories;

import com.edupack.workspace.models.GrcRisk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrcRiskRepository extends JpaRepository<GrcRisk, Long> {
    List<GrcRisk> findByDeletedFalseOrderByIdDesc();
    boolean existsByRiskCodeIgnoreCase(String riskCode);
    boolean existsByRiskCodeIgnoreCaseAndIdIsNot(String riskCode, Long id);
}
