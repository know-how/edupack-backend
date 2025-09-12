package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.edupack.Leave.context.services.HumanResourceLeaveApplicationService;
import com.edupack.Leave.context.services.commands.CreateLeaveApplication;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.commons.jpa.commands.CreateApprovalStageHistory;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    @GetMapping("/all-pay-periods-pageable")
    @Operation(summary = "Get All Pay Periods Pageable")
    public Page<HumanResourceLeaveApplication> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  leaveApplicationService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-leave-application-by-id/{leaveApplicationId}")
    @Operation(summary = "Get Leave Application by id")
    public HumanResourceLeaveApplication getLeaveApplication(@PathVariable Long leaveApplicationId) {
        return leaveApplicationService.findById(leaveApplicationId);
    }

    @Operation(summary = "Activate/Deactivate Leave Application")
    @GetMapping("/activate-leave-application/{leaveApplicationId}/{status}")
    public HumanResourceLeaveApplication activatePayPeriod(
            @PathVariable("leaveApplicationId") Long leaveApplicationId,
            @PathVariable("status") boolean status) {
        return leaveApplicationService.activateOrDeactivate(leaveApplicationId, status);
    }

//    @PostMapping("/approve-leave-application/{leaveApplicationId}")
//    @Operation(summary = "Approve Leave Application")
//    public HumanResourceLeaveApplication approveLeave(@RequestBody CreateApprovalStageHistory createApprovalStageHistory){
//        return leaveApplicationService.approveLeave(createApprovalStageHistory);
//    }

    @DeleteMapping("/soft-delete-payroll/{leaveApplicationId}")
    @ApiOperation("Delete leave application")
    public void softDelete(@PathVariable long leaveApplicationId) {
        leaveApplicationService.pseudoDelete(leaveApplicationId);
    }

    @DeleteMapping("/delete-leave-application/{leaveApplicationId}")
    @Operation(summary = "Delete leave application by id")
    public void delete(@PathVariable Long leaveApplicationId){
        leaveApplicationService.delete(leaveApplicationId);
    }
}
