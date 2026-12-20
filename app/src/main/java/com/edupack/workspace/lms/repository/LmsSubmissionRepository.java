package com.edupack.workspace.lms.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.workspace.lms.model.LmsSubmission;

import java.util.List;
import java.util.Optional;

public interface LmsSubmissionRepository extends BaseDao<LmsSubmission> {
    List<LmsSubmission> findByDeletedFalseOrderByIdDesc();
    List<LmsSubmission> findByAssignmentIdAndDeletedFalseOrderByIdDesc(Long assignmentId);
    List<LmsSubmission> findByStudentIdAndDeletedFalseOrderByIdDesc(Long studentId);
    List<LmsSubmission> findByCourseIdAndDeletedFalseOrderByIdDesc(Long courseId);
    Optional<LmsSubmission> findByAssignmentIdAndStudentIdAndDeletedFalse(Long assignmentId, Long studentId);
}
