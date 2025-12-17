package com.edupack.EmployeeEngagement.context.Repositories;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementQuestion;
import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementSection;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Repositories
 * @DATE : 09/20/2025-21:17
 */
@Repository
public interface HumanResourceEngagementQuestionRepository extends BaseDao<HumanResourceEngagementQuestion> {
    boolean existsByQuestionAndSection(String question, HumanResourceEngagementSection section);
    boolean existsByQuestionAndSectionAndIdIsNot(String question, HumanResourceEngagementSection section, Long id);

    Collection<HumanResourceEngagementQuestion> findQuestionBySection(HumanResourceEngagementSection section);
}
