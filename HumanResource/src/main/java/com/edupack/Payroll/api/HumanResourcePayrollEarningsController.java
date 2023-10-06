package com.edupack.Payroll.api;

import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Payroll.context.Models.HumanResourcePayrollEarning;
import com.edupack.Payroll.context.services.HumanResourcePayrollEarningService;
import com.edupack.Payroll.context.services.commands.CreatePayrollEarning;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.api
 * @Date 28/09/2023
 */
@RestController
@Api(tags = "Human Resource Payroll")
@RequestMapping("/v1/hr/payroll")
public class HumanResourcePayrollEarningsController {
    private final HumanResourcePayrollEarningService humanResourcePayrollEarningService;

    public HumanResourcePayrollEarningsController(HumanResourcePayrollEarningService humanResourcePayrollEarningService) {
        this.humanResourcePayrollEarningService = humanResourcePayrollEarningService;
    }

    @PostMapping("/create-earning")
    @ApiOperation("Create Payroll Earning")
    public HumanResourcePayrollEarning createEarning(@RequestBody CreatePayrollEarning createPayrollEarnings){
        return humanResourcePayrollEarningService.create(createPayrollEarnings);
    }

    @PutMapping("/update-earning/{earningId}")
    @ApiOperation("Update Payroll Earning")
    public HumanResourcePayrollEarning updateEarning(@RequestBody CreatePayrollEarning updatePayrollEarnings, @PathVariable long earningId){
        updatePayrollEarnings.setId(earningId);
        return humanResourcePayrollEarningService.create(updatePayrollEarnings);
    }

    @GetMapping("/all-payroll-earning")
    @ApiOperation("Get all Payroll Earnings")
    public Collection<HumanResourcePayrollEarning> getAllEarning(){
        return humanResourcePayrollEarningService.findAll();
    }

    @DeleteMapping("/delete-earning/{earningId}")
    @ApiOperation("Permanently Delete earning")
    public HumanResourceDepartment delete(@PathVariable long earningId) {
        humanResourcePayrollEarningService.delete(earningId);
        return null;
    }

    @DeleteMapping("/soft-delete-department/{earningId}")
    @ApiOperation("Delete Earning")
    public HumanResourcePayrollEarning softDelete(@PathVariable long earningId) {
        humanResourcePayrollEarningService.pseudoDelete(earningId);
        return null;
    }
}
