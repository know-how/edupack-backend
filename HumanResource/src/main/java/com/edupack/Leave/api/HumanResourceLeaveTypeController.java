package com.edupack.Leave.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveAttachmentType;
import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeService;
import com.edupack.Leave.context.services.commands.CreateLeaveType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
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
@AllArgsConstructor
public class HumanResourceLeaveTypeController {
    private final HumanResourceLeaveTypeService humanResourceLeaveTypeService;

    @PostMapping("/create-leave-type")
    @Operation(summary = "Create HumanResourceLeaveType")
    public HumanResourceLeaveType createLeaveType(@RequestBody CreateLeaveType createLeaveType) {
        return humanResourceLeaveTypeService.create(createLeaveType);
    }

    @PutMapping("/update-leave-type/{leaveTypeId}")
    @Operation(summary = "Update HumanResourceLeaveType")
    public HumanResourceLeaveType updatePayroll(@RequestBody CreateLeaveType updateLeaveTypeContext, @PathVariable Long leaveTypeId) {
        updateLeaveTypeContext.setId(leaveTypeId);
        return humanResourceLeaveTypeService.update(updateLeaveTypeContext);
    }

    @GetMapping("/all-leave-type")
    @Operation(summary = "Get All Leave Type")
    public Collection<HumanResourceLeaveType> getAllLeaveTypes() {
        return  humanResourceLeaveTypeService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-leave-types-pageable")
    @Operation(summary = "Get All Leave Types Pageable")
    public Page<HumanResourceLeaveType> getAllPageableTypes(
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
        return  humanResourceLeaveTypeService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Human Resource Leave Type")
    @GetMapping("/activate-leave-type/{leaveTypeId}/{status}")
    public HumanResourceLeaveType activateLeaveType(
            @PathVariable("leaveTypeId") Long leaveTypeId,
            @PathVariable("status") boolean status) {
        return humanResourceLeaveTypeService.activateOrDeactivate(leaveTypeId, status);
    }

    @GetMapping("/get-leave-type-by-id/{leaveTypeId}")
    @Operation(summary = "Get HumanResourceLeaveType by id")
    public HumanResourceLeaveType getLeaveType(@PathVariable Long leaveTypeId) {
        return humanResourceLeaveTypeService.findById(leaveTypeId);
    }

    @DeleteMapping("/delete-leave-type/{leaveTypeId}")
    @Operation(summary = "Permanently Delete leave-type")
    public void delete(@PathVariable long leaveTypeId) {
        humanResourceLeaveTypeService.delete(leaveTypeId);
    }

    @DeleteMapping("/soft-delete-leave-type/{leaveTypeId}")
    @Operation(summary = "Delete leave type by id")
    public void softDelete(@PathVariable Long leaveTypeId){
        humanResourceLeaveTypeService.pseudoDelete(leaveTypeId);
    }
}
