package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.services.RecruitmentEmployeeFromApplicantService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.services.Create.CreateEmployeeCommand;
import com.edupack.hr.context.services.HumanResourceEmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.serviceImpl
 * @Date 6/3/2023
 */
@Service
@Slf4j
public class RecruitmentEmployeeFromApplicantServiceImpl implements RecruitmentEmployeeFromApplicantService {
    /* Created by knowhow on 6/3/2023 */

    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public RecruitmentEmployeeFromApplicantServiceImpl(HumanResourceEmployeeService humanResourceEmployeeService) {
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public HumanResourceEmployee createEmployeeFromApplicant(CreateEmployeeCommand createEmployeeCommand) {
        return humanResourceEmployeeService.create(createEmployeeCommand);
    }

    @Override
    public CreateEmployeeCommand convertToDto(RecruitmentApplicantDetail recruitmentApplicantDetail) {
        try{
            CreateEmployeeCommand createEmployeeCommand = new CreateEmployeeCommand();
            createEmployeeCommand.setFirstName(recruitmentApplicantDetail.getFirstname());
            createEmployeeCommand.setLastName(recruitmentApplicantDetail.getLastname());
            createEmployeeCommand.setTitle(recruitmentApplicantDetail.getTitle());
            createEmployeeCommand.setEmail(recruitmentApplicantDetail.getEmail());
            createEmployeeCommand.setDateOfBirth(new Date(recruitmentApplicantDetail.getDate_of_birth()));
            createEmployeeCommand.setGender(recruitmentApplicantDetail.getGender());
            createEmployeeCommand.setAddress(recruitmentApplicantDetail.getAddress());
            createEmployeeCommand.setPhoneNumber(recruitmentApplicantDetail.getContact());
            createEmployeeCommand.setMaritalStatus(recruitmentApplicantDetail.getMaritalStatus());
            createEmployeeCommand.setPosition(recruitmentApplicantDetail.getId());
            return createEmployeeCommand;
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating employee dto");
        }
    }

}
 