package com.edupack.Payroll.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Payroll.context.Models.HumanResourcePayrollTimeOffType;
import com.edupack.Payroll.context.services.HumanResourcePayrollTimeOffTypeService;
import com.edupack.Payroll.context.services.commands.CreateTimeOffType;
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
 * @Package : com.edupack.Payroll.api
 * @DATE : 01/23/2025
 */
@RestController
@Tag(name = "Human Resource Payroll")
@RequestMapping("/v1/hr/payroll")
public class HumanResourcePayrollTimeOffTypeController {
    private final HumanResourcePayrollTimeOffTypeService timeOffTypeService;
    public HumanResourcePayrollTimeOffTypeController(HumanResourcePayrollTimeOffTypeService timeOffTypeService) {
        this.timeOffTypeService = timeOffTypeService;
    }
    @PostMapping("/create-time-off-type")
    @Operation(summary = "Create Time Off Type")
    public HumanResourcePayrollTimeOffType createTimeOffType(@RequestBody CreateTimeOffType createTimeOffType) {
        return timeOffTypeService.create(createTimeOffType);
    }
    @PutMapping("/update-time-off-type/{timeOffTypeId}")
    @Operation(summary = "Update Time Off Type")
    public HumanResourcePayrollTimeOffType updateTimeOffType(@RequestBody CreateTimeOffType updateTimeOffTypeContext, @PathVariable Long timeOffTypeId) {
        updateTimeOffTypeContext.setId(timeOffTypeId);
        return timeOffTypeService.update(updateTimeOffTypeContext);
    }
    @GetMapping("/all-time-off-types")
    @Operation(summary = "Get All Time Off Types")
    public Collection<HumanResourcePayrollTimeOffType> getAllTimeOffType() {
        return timeOffTypeService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-time-off-types-pageable")
    @Operation(summary = "Get All Time Off Types Pageable")
    public Page<HumanResourcePayrollTimeOffType> getAllPageableTimeOffType(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }
        Pageable pageable = PageRequest.of(page, size, sorting);
        return timeOffTypeService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Human Resource Payroll Time Off")
    @GetMapping("/activate-payroll-time-off-type/{timeOffTypeId}/{status}")
    public HumanResourcePayrollTimeOffType activateLeaveType(
            @PathVariable("timeOffTypeId") Long timeOffTypeId,
            @PathVariable("status") boolean status) {
        return timeOffTypeService.activateOrDeactivate(timeOffTypeId, status);
    }

    @GetMapping("/get-time-off-type-by-id/{timeOffTypeId}")
    @Operation(summary = "Get Time Off Type by id")
    public HumanResourcePayrollTimeOffType getTimeOffType(@PathVariable Long timeOffTypeId) {
        return timeOffTypeService.findById(timeOffTypeId);
    }
    @DeleteMapping("/delete-time-off-type/{timeOffTypeId}")
    @Operation(summary = "Delete time off type by id")
    public void delete(@PathVariable Long timeOffTypeId){
        timeOffTypeService.delete(timeOffTypeId);
    }
}
