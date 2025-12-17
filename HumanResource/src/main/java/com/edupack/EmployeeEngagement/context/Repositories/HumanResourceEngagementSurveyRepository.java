package com.edupack.EmployeeEngagement.context.Repositories;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSurvey;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Repositories
 * @DATE : 09/20/2025-21:12
 */
@Repository
public interface HumanResourceEngagementSurveyRepository extends BaseDao<HumanResourceEngagementSurvey> {
    boolean existsByTitle(String surveyName);
    boolean existsByTitleAndIdIsNot(String surveyName, Long id);
}
