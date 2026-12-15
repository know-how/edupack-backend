package com.edupack.workspace.repositories;

import com.edupack.workspace.models.ProjectRisk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRiskRepository extends JpaRepository<ProjectRisk, Long> {
    List<ProjectRisk> findByDeletedFalseOrderByIdDesc();
    List<ProjectRisk> findByProjectIdAndDeletedFalseOrderByIdDesc(Long projectId);
}
