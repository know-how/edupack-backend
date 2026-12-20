package com.edupack.workspace.lms.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.workspace.lms.model.LmsClassroom;

import java.util.List;

public interface LmsClassroomRepository extends BaseDao<LmsClassroom> {
    List<LmsClassroom> findByDeletedFalseOrderByScheduledStartAsc();
    List<LmsClassroom> findByCourseIdAndDeletedFalseOrderByScheduledStartAsc(Long courseId);
}
