package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.services.commands.StagePriorityCommand;
import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services
 * @Date 5/3/2023
 */
@Service
public interface RecruitmentApplicantApprovalStageService extends DomainService<RecruitmentApplicantApprovalStage, CreateStage, CreateStage> {
    Integer findMinimum();

    RecruitmentApplicantApprovalStage findByPriority(int priority);

    Integer findMax();

    List<RecruitmentApplicantApprovalStage> setPriorities(List<StagePriorityCommand> priority);

    RecruitmentApplicantApprovalStage getFinalStage();
}
