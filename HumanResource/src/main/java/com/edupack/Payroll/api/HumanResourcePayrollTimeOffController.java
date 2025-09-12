package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.Models.HumanResourcePayrollTimeOff;
import com.edupack.Payroll.context.services.HumanResourcePayrollTimeOffService;
import com.edupack.Payroll.context.services.commands.CreateTimeOff;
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
public class HumanResourcePayrollTimeOffController {
    private final HumanResourcePayrollTimeOffService timeOffService;
    public HumanResourcePayrollTimeOffController(HumanResourcePayrollTimeOffService timeOffService) {
        this.timeOffService = timeOffService;
    }
    
    @PostMapping("/create-time-off")
    @Operation(summary = "Create Time Off")
    public HumanResourcePayrollTimeOff createTimeOff(@RequestBody CreateTimeOff createTimeOff) {
        return timeOffService.create(createTimeOff);
    }
    
    @PutMapping("/update-time-off/{timeOffId}")
    @Operation(summary = "Update Time Off")
    public HumanResourcePayrollTimeOff updateTimeOff(@RequestBody CreateTimeOff updateTimeOffContext, @PathVariable Long timeOffId) {
        updateTimeOffContext.setId(timeOffId);
        return timeOffService.update(updateTimeOffContext);
    }
    
    @GetMapping("/all-time-offs")
    @Operation(summary = "Get All Time Offs")
    public Collection<HumanResourcePayrollTimeOff> getAllTimeOff() {
        return timeOffService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-payroll-time-off-pageable")
    @Operation(summary = "Get All Time Off Pageable")
    public Page<HumanResourcePayrollTimeOff> getAllPageable(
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
        return  timeOffService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/time-off/{id}/employees")
    public Page<HumanResourcePayrollTimeOff> getAllTimeOffEmployeesPageable(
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
        return  timeOffService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Time Off")
    @GetMapping("/activate-time-off/{timeOffId}/{status}")
    public HumanResourcePayrollTimeOff activatePayRate(
            @PathVariable("timeOffId") Long timeOffId,
            @PathVariable("status") boolean status) {
        return timeOffService.activateOrDeactivate(timeOffId, status);
    }

    @GetMapping("/get-time-off-by-id/{timeOffId}")
    @Operation(summary = "Get Time Off by id")
    public HumanResourcePayrollTimeOff getTimeOff(@PathVariable Long timeOffId) {
        return timeOffService.findById(timeOffId);
    }

    @DeleteMapping("/soft-delete-time-off/{timeOffId}")
    @Operation(summary = "Delete time off by id")
    public void softDelete(@PathVariable Long timeOffId){
        timeOffService.pseudoDelete(timeOffId);
    }
    
    @DeleteMapping("/delete-time-off/{timeOffId}")
    @Operation(summary = "Delete time off by id")
    public void delete(@PathVariable Long timeOffId){
        timeOffService.delete(timeOffId);
    }

}
