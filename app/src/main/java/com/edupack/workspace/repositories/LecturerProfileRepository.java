package com.edupack.workspace.repositories;

import com.edupack.workspace.models.LecturerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LecturerProfileRepository extends JpaRepository<LecturerProfile, Long> {
    List<LecturerProfile> findByDeletedFalseOrderByIdDesc();
    boolean existsByEmployeeId(Long employeeId);
    boolean existsByEmployeeIdAndIdIsNot(Long employeeId, Long id);
}
