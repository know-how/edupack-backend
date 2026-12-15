package com.edupack.workspace.repositories;

import com.edupack.workspace.models.LecturerCourseAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LecturerAssignmentRepository extends JpaRepository<LecturerCourseAssignment, Long> {
    List<LecturerCourseAssignment> findByDeletedFalseOrderByIdDesc();
    List<LecturerCourseAssignment> findByLecturerIdAndDeletedFalseOrderByIdDesc(Long lecturerId);
}
