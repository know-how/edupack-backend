package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumTimetableEntry;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CurriculumTimetableRepository extends BaseDao<CurriculumTimetableEntry> {

    List<CurriculumTimetableEntry> findAllByDeletedIsFalseOrderByDayOfWeekAscStartTimeAsc();

    List<CurriculumTimetableEntry> findAllByCurriculumClass_IdAndDeletedIsFalseOrderByDayOfWeekAscStartTimeAsc(Long classId);
}
