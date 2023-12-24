package com.edupack.Recruitment.context.services;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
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
