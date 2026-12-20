package com.edupack.workspace.lms.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.workspace.lms.model.LmsCourseContent;

import java.util.List;

public interface LmsCourseContentRepository extends BaseDao<LmsCourseContent> {
    List<LmsCourseContent> findByDeletedFalseOrderByIdDesc();
    List<LmsCourseContent> findByCourseIdAndDeletedFalseOrderByIdDesc(Long courseId);
}
