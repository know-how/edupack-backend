package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantDetailRepository;
import com.edupack.Recruitment.context.services.RecruitmentEmployeeFromApplicantService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.enums.EmploymentStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.Random;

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
    private final RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository;

    public RecruitmentEmployeeFromApplicantServiceImpl(HumanResourceEmployeeService humanResourceEmployeeService, RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository) {
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.recruitmentApplicantDetailRepository = recruitmentApplicantDetailRepository;
    }

    @Override
    public HumanResourceEmployee createEmployeeFromApplicant(CreateEmployeeCommand createEmployeeCommand) {
        try{
            val applicant = recruitmentApplicantDetailRepository.findById(createEmployeeCommand.getApplicant())
                    .orElseThrow(() -> new InvalidRequestException("Applicant not found"));
            applicant.setEmploymentStatus(EmploymentStatus.ACCEPTED);
            recruitmentApplicantDetailRepository.save(applicant);
            return humanResourceEmployeeService.create(createEmployeeCommand);
        }catch (Exception e) {
            throw new InvalidRequestException(e.getMessage());
        }
    }

    @Override
    public CreateEmployeeCommand convertToDto(RecruitmentApplicantDetail recruitmentApplicantDetail) {
        try{
            CreateEmployeeCommand createEmployeeCommand = new CreateEmployeeCommand();
            createEmployeeCommand.setFirstname(recruitmentApplicantDetail.getFirstname());
            createEmployeeCommand.setLastname(recruitmentApplicantDetail.getLastname());
            createEmployeeCommand.setTitle(recruitmentApplicantDetail.getTitle());
            createEmployeeCommand.setEmail(recruitmentApplicantDetail.getEmail());
            createEmployeeCommand.setDateOfBirth(recruitmentApplicantDetail.getDateOfBirth());
            createEmployeeCommand.setGender(recruitmentApplicantDetail.getGender());
            createEmployeeCommand.setAddress(recruitmentApplicantDetail.getAddress());
            createEmployeeCommand.setPhoneNumber(recruitmentApplicantDetail.getPhoneNumber());
            createEmployeeCommand.setMaritalStatus(recruitmentApplicantDetail.getMaritalStatus());
            createEmployeeCommand.setApplicant(recruitmentApplicantDetail.getId());

            createEmployeeCommand.setEcnumber(generateEcNumber());
            createEmployeeCommand.setEmploymentStatus(EmploymentStatus.ACCEPTED);
            createEmployeeCommand.setNationalId(recruitmentApplicantDetail.getNationalId());
            createEmployeeCommand.setJoiningDate(LocalDate.now());
            createEmployeeCommand.setNationality(recruitmentApplicantDetail.getNationality());
            return createEmployeeCommand;
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating employee dto");
        }
    }

    private String generateEcNumber() {
        Random random = new Random();
        int randomNumber= 1000000 + random.nextInt(999999); //generates between 1000000 and 9999999
        return String.valueOf(randomNumber);
    }

}
 