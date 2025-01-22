package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.Repositories
 * @DATE : 01/18/2025
 */
@Repository
public interface CurriculumGradingCriteriaRepository extends BaseDao<CurriculumGradingCriteria>
{
    boolean existsByTitle(String name);
    boolean existsByTitleAndIdIsNot(String name, Long id);
}
