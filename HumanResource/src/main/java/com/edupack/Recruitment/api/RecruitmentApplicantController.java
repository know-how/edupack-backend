package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentEmployeeFromApplicantService;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.val;
import org.springframework.web.bind.annotation.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 6/3/2023
 */
@RestController
@Api("Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantController {
    /* Created by knowhow on 6/3/2023 */

    private final RecruitmentEmployeeFromApplicantService recruitmentEmployeeFromApplicantService;
    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;

    public RecruitmentApplicantController(RecruitmentEmployeeFromApplicantService recruitmentEmployeeFromApplicantService, RecruitmentApplicantDetailService recruitmentApplicantDetailService) {
        this.recruitmentEmployeeFromApplicantService = recruitmentEmployeeFromApplicantService;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
    }

    @PostMapping("/create-applicant-approval-stage/{applicantId}")
    @ApiOperation("Create employee from applicant data")
    public HumanResourceEmployee createEmployeeFromApplicantData( @PathVariable long applicantId) {
        val applicant =  recruitmentApplicantDetailService.findById(applicantId);
        val createEmployee =  recruitmentEmployeeFromApplicantService.convertToDto(applicant);
        return recruitmentEmployeeFromApplicantService.createEmployeeFromApplicant(createEmployee);
    }
}
 