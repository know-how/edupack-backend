package com.edupack.hr.context.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hr.context.models.HumanResourceEmployeeGrade;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.repositories
 * @Date 14/11/2022
 */
@Repository
public interface HumanResourceEmployeeGradeRepository extends BaseDao<HumanResourceEmployeeGrade> {
    boolean existsByGrade(String grade);

    boolean existsByGradeAndIdIsNot(String grade, long id);
}
