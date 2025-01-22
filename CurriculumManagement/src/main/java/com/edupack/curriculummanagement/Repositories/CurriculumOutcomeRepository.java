package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.Repositories
 * @DATE : 01/18/2025
 */
@Repository
public interface CurriculumOutcomeRepository extends BaseDao<CurriculumOutcome> {
    boolean existsByTitle(String title);
    boolean existsByTitleAndIdIsNot(String title, Long id);
}
