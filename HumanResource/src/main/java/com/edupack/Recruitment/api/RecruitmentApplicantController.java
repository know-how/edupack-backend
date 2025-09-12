package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.RecruitmentEmployeeFromApplicantService;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Recruitment.context.services.RecruitmentJobVacantService;
import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 6/3/2023
 */
@RestController
@Tag(name ="Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment/applicants")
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

    /* Applicant Details */
    @PostMapping("/create-applicant-detail")
    @Operation(summary = "Create Applicant Detail")
    public RecruitmentApplicantDetail createApplicantDetail(@RequestBody CreateApplicant createApplicant) {
        return recruitmentApplicantDetailService.create(createApplicant);
    }

    @PutMapping("/update-applicant-detail/{applicantId}")
    @Operation(summary = "Update Applicant Detail")
    public RecruitmentApplicantDetail updateApplicantDetail(@RequestBody CreateApplicant updateApplicantContext, @PathVariable long applicantId) {
        updateApplicantContext.setId(applicantId);
        return recruitmentApplicantDetailService.update(updateApplicantContext);
    }

    @GetMapping("/all-applicant-details")
    @Operation(summary = "Get All Applicant Details")
    public Collection<RecruitmentApplicantDetail> getAllApplicantDetails() {
        return recruitmentApplicantDetailService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-applicant-details-pageable")
    @Operation(summary = "Get All Applicant Details Pageable")
    public Page<RecruitmentApplicantDetail> getAllApplicantDetailsPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return recruitmentApplicantDetailService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/activate-applicant/{applicantId}/{status}")
    @Operation(summary = "Activate/Deactivate Applicant")
    public RecruitmentApplicantDetail activateApplicant(
            @PathVariable("applicantId") Long applicantId,
            @PathVariable("status") boolean status) {
        return recruitmentApplicantDetailService.activateOrDeactivate(applicantId, status);
    }

    @GetMapping("/get-applicant-by-id/{applicantId}")
    @Operation(summary = "Get Applicant by ID")
    public RecruitmentApplicantDetail getApplicantById(@PathVariable long applicantId) {
        return recruitmentApplicantDetailService.findById(applicantId);
    }

    @DeleteMapping("/delete-applicant/{applicantId}")
    @Operation(summary = "Permanently Delete Applicant")
    public void deleteApplicant(@PathVariable long applicantId) {
        recruitmentApplicantDetailService.delete(applicantId);
    }

    @DeleteMapping("/soft-delete-applicant/{applicantId}")
    @Operation(summary = "Soft Delete Applicant")
    public void softDeleteApplicant(@PathVariable long applicantId) {
        recruitmentApplicantDetailService.pseudoDelete(applicantId);
    }
    /* End Applicant Details */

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