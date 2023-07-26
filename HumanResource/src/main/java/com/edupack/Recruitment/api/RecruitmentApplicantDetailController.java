package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.models.RecruitmentApplicantDetail;
import com.edupack.enums.Status;
import com.edupack.Recruitment.context.services.RecruitmentApplicantDetailService;
import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 20/2/2023
 */
@RestController
@Api("Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantDetailController {
    /* Created by knowhow on 20/2/2023 */

    private final RecruitmentApplicantDetailService recruitmentApplicantDetailService;

    public RecruitmentApplicantDetailController(RecruitmentApplicantDetailService recruitmentApplicantDetailService) {
        this.recruitmentApplicantDetailService = recruitmentApplicantDetailService;
    }

    /*Job Categories*/
    @PostMapping("/create-applicant-details")
    @ApiOperation("Create Job applicant details")
    public RecruitmentApplicantDetail createApplicantDetails(@RequestBody CreateApplicant createApplicantDetails) {
        createApplicantDetails.setStatus(Status.NEW_APPLICANT);
        return recruitmentApplicantDetailService.create(createApplicantDetails);
    }

    @PutMapping("/update-applicant-details/{applicantId}")
    @ApiOperation("Update job applicant details")
    public RecruitmentApplicantDetail updateApplicantDetails(@RequestBody CreateApplicant updateApplicant, @PathVariable long applicantId) {
        updateApplicant.setId(applicantId);
        return recruitmentApplicantDetailService.update(updateApplicant);
    }

    @GetMapping("/apply-for-vacant/{applicantId}/{vacantId}")
    @ApiOperation("Apply for a job")
    public RecruitmentApplicantDetail applyingForVacant(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApplicantDetailService.applyForManagerVacant(applicantId, vacantId);
    }

    @GetMapping("/all-applicant")
    @ApiOperation("Get all applicant")
    public Collection<RecruitmentApplicantDetail> getAllApplicant (){
        return recruitmentApplicantDetailService.findAll();
    }

    @DeleteMapping("/delete-applicant/{applicantId}")
    @ApiOperation("Permanently Delete applicant")
    public RecruitmentApplicantDetail delete(@PathVariable long applicantId) {
        recruitmentApplicantDetailService.delete(applicantId);
        return null;
    }

    @DeleteMapping("/soft-delete-category/{applicantId}")
    @ApiOperation("Delete applicant")
    public RecruitmentApplicantDetail softDelete(@PathVariable long applicantId) {
        recruitmentApplicantDetailService.pseudoDelete(applicantId);
        return null;
    }
}
 