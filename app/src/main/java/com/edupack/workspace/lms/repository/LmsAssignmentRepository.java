package com.edupack.workspace.lms.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.workspace.lms.model.LmsAssignment;

import java.util.List;

public interface LmsAssignmentRepository extends BaseDao<LmsAssignment> {
    List<LmsAssignment> findByDeletedFalseOrderByIdDesc();
    List<LmsAssignment> findByCourseIdAndDeletedFalseOrderByIdDesc(Long courseId);
    List<LmsAssignment> findByCourseIdAndPublishedTrueAndDeletedFalseOrderByDueDateAsc(Long courseId);
}
