package com.edupack.workspace.repositories;

import com.edupack.workspace.models.GrcComplianceRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrcComplianceRepository extends JpaRepository<GrcComplianceRequirement, Long> {
    List<GrcComplianceRequirement> findByDeletedFalseOrderByIdDesc();
    boolean existsByRequirementCodeIgnoreCase(String requirementCode);
    boolean existsByRequirementCodeIgnoreCaseAndIdIsNot(String requirementCode, Long id);
}
