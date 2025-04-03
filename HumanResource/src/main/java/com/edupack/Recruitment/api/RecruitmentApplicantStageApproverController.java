package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantStageApprover;
import com.edupack.Recruitment.context.services.RecruitmentApplicantStageApproverService;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentStageApprover;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantStageApproverController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantStageApproverService recruitmentApplicantStageApproverService;

    public RecruitmentApplicantStageApproverController(RecruitmentApplicantStageApproverService recruitmentApplicantStageApproverService) {
        this.recruitmentApplicantStageApproverService = recruitmentApplicantStageApproverService;
    }

    @PostMapping("/create-recruitment-stage-approver")
    @Operation(summary = "Add recruitment stage approver")
    public List<RecruitmentApplicantStageApprover> addStageApprover(@RequestBody List<CreateRecruitmentStageApprover> createStageApprover) {
        return recruitmentApplicantStageApproverService.batchCreate(createStageApprover);
    }

    @DeleteMapping("/remove-recruitment-stage-approver/{stageId}/{approver}")
    @ApiOperation("Add recruitment stage approver")
    public String removeStageApprover(@PathVariable long stageId, @PathVariable long approver) {
        return recruitmentApplicantStageApproverService.removeApprover(stageId,approver);
    }
}
 