package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.models.RecruitmentApplicantExperience;
import com.edupack.Recruitment.context.models.RecruitmentApplicantInterview;
import com.edupack.Recruitment.context.services.RecruitmentApplicantInterviewService;
import com.edupack.Recruitment.context.services.commands.CreateInterview;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */

@RestController
@Api("Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantInterviewController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantInterviewService recruitmentApplicantInterviewService;

    public RecruitmentApplicantInterviewController(RecruitmentApplicantInterviewService recruitmentApplicantInterviewService) {
        this.recruitmentApplicantInterviewService = recruitmentApplicantInterviewService;
    }


    @PostMapping("/create-applicant-interview")
    @ApiOperation("Create Job applicant interview")
    public RecruitmentApplicantInterview createApplicantInterview(@RequestBody CreateInterview createInterview) {
        return recruitmentApplicantInterviewService.create(createInterview);
    }

    @PutMapping("/update-applicant-interview/{interviewId}")
    @ApiOperation("Update job applicant interview")
    public RecruitmentApplicantInterview updateInterview(@RequestBody CreateInterview updateInterview, @PathVariable long interviewId) {
        updateInterview.setId(interviewId);
        return recruitmentApplicantInterviewService.update(updateInterview);
    }

    @DeleteMapping("/delete-experience/{interviewId}")
    @ApiOperation("Permanently Delete Interview")
    public RecruitmentApplicantExperience delete(@PathVariable long interviewId) {
        recruitmentApplicantInterviewService.delete(interviewId);
        return null;
    }

    @DeleteMapping("/soft-delete-interview/{interviewId}")
    @ApiOperation("Delete applicant experience")
    public RecruitmentApplicantExperience softDelete(@PathVariable long interviewId) {
        recruitmentApplicantInterviewService.pseudoDelete(interviewId);
        return null;
    }
}
 