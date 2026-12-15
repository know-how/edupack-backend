package com.edupack.workspace.repositories;

import com.edupack.workspace.models.ProjectMilestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectMilestoneRepository extends JpaRepository<ProjectMilestone, Long> {
    List<ProjectMilestone> findByDeletedFalseOrderByIdDesc();
    List<ProjectMilestone> findByProjectIdAndDeletedFalseOrderByIdDesc(Long projectId);
}
