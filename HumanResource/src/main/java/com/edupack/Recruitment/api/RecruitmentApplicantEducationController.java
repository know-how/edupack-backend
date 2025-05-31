package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantEducation;
import com.edupack.Recruitment.context.services.RecruitmentApplicantEducationService;
import com.edupack.Recruitment.context.services.commands.CreateEducation;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */
@RestController
@Tag(name ="Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantEducationController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantEducationService recruitmentApplicantEducationService;

    public RecruitmentApplicantEducationController(RecruitmentApplicantEducationService recruitmentApplicantEducationService) {
        this.recruitmentApplicantEducationService = recruitmentApplicantEducationService;
    }

    @PostMapping("/create-applicant-education")
    @Operation(summary = "Create Job applicant certificates")
    public RecruitmentApplicantEducation createApplicantEducation(@RequestBody CreateEducation createEducation) {
        return recruitmentApplicantEducationService.create(createEducation);
    }

    @PutMapping("/update-applicant-education/{educationId}")
    @Operation(summary = "Update job applicant education")
    public RecruitmentApplicantEducation updateEducation(@RequestBody CreateEducation updateEducation, @PathVariable long educationId) {
        updateEducation.setId(educationId);
        return recruitmentApplicantEducationService.update(updateEducation);
    }

    @DeleteMapping("/delete-education/{educationId}")
    @Operation(summary = "Permanently Delete education")
    public RecruitmentApplicantEducation delete(@PathVariable long educationId) {
        recruitmentApplicantEducationService.delete(educationId);
        return null;
    }

    @DeleteMapping("/soft-delete-education/{educationId}")
    @Operation(summary = "Delete applicant education")
    public RecruitmentApplicantEducation softDelete(@PathVariable long educationId) {
        recruitmentApplicantEducationService.pseudoDelete(educationId);
        return null;
    }
}
 