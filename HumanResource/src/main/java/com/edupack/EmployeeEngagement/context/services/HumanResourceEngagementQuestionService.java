package com.edupack.EmployeeEngagement.context.services;

import com.edupack.EmployeeEngagement.context.Models.HumanResourceEngagementQuestion;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementBatchQuestionSaveDTO;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementQuestion;
import com.edupack.commons.service.DomainService;

import java.util.Collection;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services
 * @DATE : 09/20/2025-23:47
 */
public interface HumanResourceEngagementQuestionService extends DomainService<HumanResourceEngagementQuestion, CreateHumanResourceEngagementQuestion, CreateHumanResourceEngagementQuestion> {
    Collection<HumanResourceEngagementQuestion> findQuestionBySection(Long sectionId);
    List<HumanResourceEngagementQuestion> batchSaveOrUpdate(List<CreateHumanResourceEngagementBatchQuestionSaveDTO> questionDTOs);
}
