package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantExperience;
import com.edupack.Recruitment.context.services.RecruitmentApplicantExperienceService;
import com.edupack.Recruitment.context.services.commands.CreateExperience;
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
public class RecruitmentApplicantExperienceController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantExperienceService recruitmentApplicantExperienceService;

    public RecruitmentApplicantExperienceController(RecruitmentApplicantExperienceService recruitmentApplicantExperienceService) {
        this.recruitmentApplicantExperienceService = recruitmentApplicantExperienceService;
    }

    @PostMapping("/create-applicant-experience")
    @Operation(summary = "Create Job applicant experience")
    public RecruitmentApplicantExperience createApplicantExperience(@RequestBody CreateExperience createExperience) {
        return recruitmentApplicantExperienceService.create(createExperience);
    }

    @PutMapping("/update-applicant-experience/{experienceId}")
    @Operation(summary = "Update job applicant experience")
    public RecruitmentApplicantExperience updateExperience(@RequestBody CreateExperience updateExperience, @PathVariable long experienceId) {
        updateExperience.setId(experienceId);
        return recruitmentApplicantExperienceService.update(updateExperience);
    }

    @DeleteMapping("/delete-experience/{experienceId}")
    @Operation(summary = "Permanently Delete education")
    public RecruitmentApplicantExperience delete(@PathVariable long experienceId) {
        recruitmentApplicantExperienceService.delete(experienceId);
        return null;
    }

    @DeleteMapping("/soft-delete-education/{experienceId}")
    @Operation(summary = "Delete applicant experience")
    public RecruitmentApplicantExperience softDelete(@PathVariable long experienceId) {
        recruitmentApplicantExperienceService.pseudoDelete(experienceId);
        return null;
    }
}
 