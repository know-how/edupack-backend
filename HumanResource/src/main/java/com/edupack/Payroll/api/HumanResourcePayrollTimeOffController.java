package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollTimeOff;
import com.edupack.Payroll.context.services.HumanResourcePayrollTimeOffService;
import com.edupack.Payroll.context.services.commands.CreateTimeOff;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
    
    @GetMapping("/get-time-off-by-id/{timeOffId}")
    @Operation(summary = "Get Time Off by id")
    public HumanResourcePayrollTimeOff getTimeOff(@PathVariable Long timeOffId) {
        return timeOffService.findById(timeOffId);
    }
    
    @DeleteMapping("/delete-time-off/{timeOffId}")
    @Operation(summary = "Delete time off by id")
    public void delete(@PathVariable Long timeOffId){
        timeOffService.delete(timeOffId);
    }

}
