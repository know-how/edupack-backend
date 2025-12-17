package com.edupack.EmployeeEngagement.context.Repositories;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementAnswerCategory;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Repositories
 * @DATE : 09/20/2025-22:38
 */
@Repository
public interface HumanResourceEngagementAnswerCategoryRepository extends BaseDao<HumanResourceEngagementAnswerCategory> {
    boolean existsByCategory(String category);
    boolean existsByCategoryAndIdIsNot(String category, Long id);
}
