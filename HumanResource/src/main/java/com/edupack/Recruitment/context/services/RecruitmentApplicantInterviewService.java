package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.models.RecruitmentApplicantInterview;
import com.edupack.Recruitment.context.services.commands.CreateInterview;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services
 * @Date 5/3/2023
 */
@Service
public interface RecruitmentApplicantInterviewService extends DomainService<RecruitmentApplicantInterview, CreateInterview, CreateInterview> {
}
