package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeService;
import com.edupack.Leave.context.services.commands.CreateLeaveType;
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
public class HumanResourceLeaveTypeController {
    private final HumanResourceLeaveTypeService humanResourceLeaveTypeService;

    public HumanResourceLeaveTypeController(HumanResourceLeaveTypeService humanResourceLeaveTypeService) {
        this.humanResourceLeaveTypeService = humanResourceLeaveTypeService;
    }

    @PostMapping("/create-leaveType")
    @Operation(summary = "Create HumanResourceLeaveType")
    public HumanResourceLeaveType createLeaveType(@RequestBody CreateLeaveType createLeaveType) {
        return humanResourceLeaveTypeService.create(createLeaveType);
    }
    @PutMapping("/update-leaveType/{leaveTypeId}")
    @Operation(summary = "Update HumanResourceLeaveType")
    public HumanResourceLeaveType updatePayroll(@RequestBody CreateLeaveType updateLeaveTypeContext, @PathVariable Long leaveTypeId) {
        updateLeaveTypeContext.setId(leaveTypeId);
        return humanResourceLeaveTypeService.update(updateLeaveTypeContext);
    }

    @GetMapping("/all-payrolls")
    @Operation(summary = "Get All Payrolls")
    public Collection<HumanResourceLeaveType> getAllPayroll() {
        return  humanResourceLeaveTypeService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Activate/Deactivate HumanResourceLeaveType")
    @GetMapping("/activate-leaveType/{leaveTypeId}/{status}")
    public HumanResourceLeaveType activatePayroll(
            @PathVariable("leaveTypeId") Long leaveTypeId,
            @PathVariable("status") boolean status) {
        return humanResourceLeaveTypeService.activateOrDeactivate(leaveTypeId, status);
    }

    @GetMapping("/get-leave-type-by-id/{leaveTypeId}")
    @Operation(summary = "Get HumanResourceLeaveType by id")
    public HumanResourceLeaveType getPayroll(@PathVariable Long leaveTypeId) {
        return humanResourceLeaveTypeService.findById(leaveTypeId);
    }

    @DeleteMapping("/delete-leave-type/{leaveTypeId}")
    @Operation(summary = "Delete leave type by id")
    public void delete(@PathVariable Long leaveTypeId){
        humanResourceLeaveTypeService.delete(leaveTypeId);
    }
}
