package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services
 * @Date 15/11/2022
 */
@Service
public interface RecruitmentApplicantDetailService extends DomainService<RecruitmentApplicantDetail, CreateApplicant, CreateApplicant> {
    RecruitmentApplicantDetail applyForManagerVacant(long applicantId,long vacantId);
    RecruitmentApplicantDetail findByNationalId(String applicantId);
}
