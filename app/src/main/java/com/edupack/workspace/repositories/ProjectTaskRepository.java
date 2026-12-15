package com.edupack.workspace.repositories;

import com.edupack.workspace.models.ProjectTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectTaskRepository extends JpaRepository<ProjectTask, Long> {
    List<ProjectTask> findByDeletedFalseOrderByIdDesc();
    List<ProjectTask> findByProjectIdAndDeletedFalseOrderByIdDesc(Long projectId);
}
