package com.edupack.Recruitment.context.services;

import com.edupack.Leave.context.services.commands.CreateLeaveStageApprover;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantStageApprover;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentStageApprover;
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
public interface RecruitmentApplicantStageApproverService extends DomainService<RecruitmentApplicantStageApprover, CreateRecruitmentStageApprover, CreateRecruitmentStageApprover> {
    List<RecruitmentApplicantStageApprover> batchCreate(List<CreateRecruitmentStageApprover> approvers);
    String removeApprover(long stageId,long approver);
}
