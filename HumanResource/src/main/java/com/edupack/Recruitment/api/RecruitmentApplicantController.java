package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentEmployeeFromApplicantService;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Recruitment.context.services.RecruitmentJobVacantService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.val;
import org.springframework.web.bind.annotation.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 6/3/2023
 */
@RestController
@Tag(name ="Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantController {
    /* Created by knowhow on 6/3/2023 */

    private final RecruitmentEmployeeFromApplicantService recruitmentEmployeeFromApplicantService;
    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;
    private final RecruitmentJobVacantService recruitmentJobVacantService;

    public RecruitmentApplicantController(RecruitmentEmployeeFromApplicantService recruitmentEmployeeFromApplicantService, RecruitmentApplicantDetailService recruitmentApplicantDetailService, RecruitmentJobVacantService recruitmentJobVacantService) {
        this.recruitmentEmployeeFromApplicantService = recruitmentEmployeeFromApplicantService;
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
        this.recruitmentJobVacantService = recruitmentJobVacantService;
    }

    @GetMapping("/add-applicant-to-employee-database/{applicantId}/{vacantId}")
    @Operation(summary = "Create employee from applicant data")
    public HumanResourceEmployee createEmployeeFromApplicantData( @PathVariable long applicantId, @PathVariable long vacantId) {
        val applicant =  recruitmentApplicantDetailService.findById(applicantId);
        val vacant = recruitmentJobVacantService.findById(vacantId);
        val createEmployee =  recruitmentEmployeeFromApplicantService.convertToDto(applicant);
        createEmployee.setPosition(vacant.getDesignation().getId());
        createEmployee.setType(vacant.getJobType());
        createEmployee.setDepartment(vacant.getSubDepartment().getDepartment().getId());
        createEmployee.setSubDepartment(vacant.getSubDepartment().getId());
        if (vacant.getSection() != null) {
            createEmployee.setSection(vacant.getSection().getId());
        }
        return recruitmentEmployeeFromApplicantService.createEmployeeFromApplicant(createEmployee);
    }
}
 