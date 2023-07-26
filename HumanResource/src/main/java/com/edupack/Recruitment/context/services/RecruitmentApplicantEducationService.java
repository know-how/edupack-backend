package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.models.RecruitmentApplicantEducation;
import com.edupack.Recruitment.context.services.commands.CreateEducation;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services
 * @Date 3/3/2023
 */
@Service
public interface RecruitmentApplicantEducationService extends DomainService<RecruitmentApplicantEducation, CreateEducation, CreateEducation> {
}
