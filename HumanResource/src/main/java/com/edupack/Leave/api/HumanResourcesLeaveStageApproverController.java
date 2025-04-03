package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourcesLeaveStageApprover;
import com.edupack.Leave.context.services.HumanResourcesLeaveStageApproverService;
import com.edupack.Leave.context.services.commands.CreateLeaveStageApprover;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.api
 * @DATE : 01/24/2025
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourcesLeaveStageApproverController {
    private final HumanResourcesLeaveStageApproverService rumanResourceLeaveStageApproverService;

    public HumanResourcesLeaveStageApproverController(HumanResourcesLeaveStageApproverService rumanResourceLeaveStageApproverService) {
        this.rumanResourceLeaveStageApproverService = rumanResourceLeaveStageApproverService;
    }

    @PostMapping("/create-leave-stage-approver")
    @Operation(summary = "Add leave stage approver")
    public List<HumanResourcesLeaveStageApprover> addStageApprover(@RequestBody List<CreateLeaveStageApprover> createStageApprover) {
        return rumanResourceLeaveStageApproverService.batchCreate(createStageApprover);
    }

    @DeleteMapping("/remove-leave-stage-approver/{stageId}/{approver}")
    @ApiOperation("Add leave stage approver")
    public String removeStageApprover(@PathVariable long stageId, @PathVariable long approver) {
        return rumanResourceLeaveStageApproverService.removeApprover(stageId,approver);
    }
}
