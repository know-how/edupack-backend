package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.edupack.Leave.context.services.HumanResourceLeaveApplicationService;
import com.edupack.Leave.context.services.commands.CreateLeaveApplication;
import com.edupack.commons.jpa.commands.CreateApprovalStageHistory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.api
 * @DATE : 01/24/2025
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourceLeaveApplicationController {
    private final HumanResourceLeaveApplicationService leaveApplicationService;
    public HumanResourceLeaveApplicationController(HumanResourceLeaveApplicationService leaveApplicationService) {
        this.leaveApplicationService = leaveApplicationService;
    }
    @PostMapping("/create-leave-application")
    @Operation(summary = "Create Leave Application")
    public HumanResourceLeaveApplication createLeaveApplication(@RequestBody CreateLeaveApplication createLeaveApplication) {
        return leaveApplicationService.create(createLeaveApplication);
    }

    @PutMapping("/update-leave-application/{leaveApplicationId}")
    @Operation(summary = "Update Leave Application")
    public HumanResourceLeaveApplication updateLeaveApplication(@RequestBody CreateLeaveApplication updateLeaveApplicationContext, @PathVariable Long leaveApplicationId) {
        updateLeaveApplicationContext.setId(leaveApplicationId);
        return  leaveApplicationService.update(updateLeaveApplicationContext);
    }
    @GetMapping("/all-leave-applications")
    @Operation(summary = "Get All Leave Applications")
    public Collection<HumanResourceLeaveApplication> getAllLeaveApplication() {
        return leaveApplicationService.findAllAndDeletedIsFalse();
    }
    @GetMapping("/get-leave-application-by-id/{leaveApplicationId}")
    @Operation(summary = "Get Leave Application by id")
    public HumanResourceLeaveApplication getLeaveApplication(@PathVariable Long leaveApplicationId) {
        return leaveApplicationService.findById(leaveApplicationId);
    }
//    @PostMapping("/approve-leave-application/{leaveApplicationId}")
//    @Operation(summary = "Approve Leave Application")
//    public HumanResourceLeaveApplication approveLeave(@RequestBody CreateApprovalStageHistory createApprovalStageHistory){
//        return leaveApplicationService.approveLeave(createApprovalStageHistory);
//    }

    @DeleteMapping("/delete-leave-application/{leaveApplicationId}")
    @Operation(summary = "Delete leave application by id")
    public void delete(@PathVariable Long leaveApplicationId){
        leaveApplicationService.delete(leaveApplicationId);
    }
}
