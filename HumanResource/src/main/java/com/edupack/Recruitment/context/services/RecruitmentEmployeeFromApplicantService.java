package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.models.RecruitmentApplicantDetail;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.services.Create.CreateEmployeeCommand;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services
 * @Date 6/3/2023
 */
@Service
public interface RecruitmentEmployeeFromApplicantService {
    HumanResourceEmployee createEmployeeFromApplicant(CreateEmployeeCommand createEmployeeCommand);
    CreateEmployeeCommand convertToDto(RecruitmentApplicantDetail recruitmentApplicantDetail);
}
