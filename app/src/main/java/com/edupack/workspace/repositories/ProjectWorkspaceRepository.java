package com.edupack.workspace.repositories;

import com.edupack.workspace.models.ProjectWorkspace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectWorkspaceRepository extends JpaRepository<ProjectWorkspace, Long> {
    List<ProjectWorkspace> findByDeletedFalseOrderByIdDesc();
    boolean existsByProjectCodeIgnoreCase(String projectCode);
    boolean existsByProjectCodeIgnoreCaseAndIdIsNot(String projectCode, Long id);
}
