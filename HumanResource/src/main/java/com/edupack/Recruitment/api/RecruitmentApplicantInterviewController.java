package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantExperience;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantInterview;
import com.edupack.Recruitment.context.services.RecruitmentApplicantInterviewService;
import com.edupack.Recruitment.context.services.commands.CreateInterview;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */

@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantInterviewController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantInterviewService recruitmentApplicantInterviewService;

    public RecruitmentApplicantInterviewController(RecruitmentApplicantInterviewService recruitmentApplicantInterviewService) {
        this.recruitmentApplicantInterviewService = recruitmentApplicantInterviewService;
    }

    @GetMapping("/get-applicant-interview/{applicantId}/{vacantId}")
    @Operation(summary = "Get Job applicant interview")
    public Collection<RecruitmentApplicantInterview> getApplicantInterview(@PathVariable long applicantId, @PathVariable long vacantId) {
        return recruitmentApplicantInterviewService.getRecruitmentApplicantInterviews(applicantId,vacantId);
    }

    @PostMapping("/create-applicant-interview")
    @Operation(summary = "Create Job applicant interview")
    public RecruitmentApplicantInterview createApplicantInterview(@RequestBody CreateInterview createInterview) {
        System.out.println(createInterview);
        return recruitmentApplicantInterviewService.create(createInterview);
    }

    @PutMapping("/update-applicant-interview/{interviewId}")
    @Operation(summary = "Update job applicant interview")
    public RecruitmentApplicantInterview updateInterview(@RequestBody CreateInterview updateInterview, @PathVariable long interviewId) {
        updateInterview.setId(interviewId);
        return recruitmentApplicantInterviewService.update(updateInterview);
    }

    @DeleteMapping("/delete-experience/{interviewId}")
    @Operation(summary = "Permanently Delete Interview")
    public RecruitmentApplicantExperience delete(@PathVariable long interviewId) {
        recruitmentApplicantInterviewService.delete(interviewId);
        return null;
    }

    @DeleteMapping("/soft-delete-interview/{interviewId}")
    @Operation(summary = "Delete applicant experience")
    public RecruitmentApplicantExperience softDelete(@PathVariable long interviewId) {
        recruitmentApplicantInterviewService.pseudoDelete(interviewId);
        return null;
    }
}
 