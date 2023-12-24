package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantStageApprover;
import com.edupack.Recruitment.context.services.RecruitmentApplicantStageApproverService;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentStageApprover;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */
@RestController
@Api("Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantStageApproverController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantStageApproverService recruitmentApplicantStageApproverService;

    public RecruitmentApplicantStageApproverController(RecruitmentApplicantStageApproverService recruitmentApplicantStageApproverService) {
        this.recruitmentApplicantStageApproverService = recruitmentApplicantStageApproverService;
    }

    @PostMapping("/create-recruitment-stage-approver")
    @ApiOperation("Add recruitment stage approver")
    public RecruitmentApplicantStageApprover addStageApprover(@RequestBody CreateRecruitmentStageApprover createStageApprover) {
        return recruitmentApplicantStageApproverService.create(createStageApprover);
    }

//    @PostMapping("/remove-recruitment-stage-approver")
//    @ApiOperation("Add recruitment stage approver")
//    public RecruitmentApplicantStageApprover removeStageApprover(@PathVariable long stageId, @RequestBody List<Long> approver) {
//        return recruitmentApplicantStageApproverService.delete(stageId);
//    }
}
 