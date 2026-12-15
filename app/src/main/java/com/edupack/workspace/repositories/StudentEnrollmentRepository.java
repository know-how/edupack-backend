package com.edupack.workspace.repositories;

import com.edupack.workspace.models.StudentCourseEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentEnrollmentRepository extends JpaRepository<StudentCourseEnrollment, Long> {
    List<StudentCourseEnrollment> findByDeletedFalseOrderByIdDesc();
    List<StudentCourseEnrollment> findByStudentIdAndDeletedFalseOrderByIdDesc(Long studentId);
}
