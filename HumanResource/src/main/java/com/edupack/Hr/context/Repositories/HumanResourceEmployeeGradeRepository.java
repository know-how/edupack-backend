package com.edupack.Hr.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.Models.HumanResourceEmployeeGrade;
import org.springframework.stereotype.Repository;

import java.util.Optional;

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

    Optional<HumanResourceEmployeeGrade> findByGrade(String grade);
}
