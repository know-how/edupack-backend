package com.edupack.Hr.api;

import com.edupack.Hr.context.Models.HumanResourceEmployeeBank;
import com.edupack.Hr.context.services.commands.CreateEmployeeBankDetailes;
import com.edupack.Hr.context.services.HumanResourceEmployeeBankService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 15/11/2022
 */
@RestController
@Tag(name = "Human Resource employee bank details")
@RequestMapping("/v1/hr")
public class EmployeeBankDetails {
    /* Created by knowhow on 15/11/2022 */

    private final HumanResourceEmployeeBankService humanResourceEmployeeBankService;

    public EmployeeBankDetails(HumanResourceEmployeeBankService humanResourceEmployeeBankService) {
        this.humanResourceEmployeeBankService = humanResourceEmployeeBankService;
    }

    @PostMapping("/employee-bank/create")
    @Operation(summary = "Create Employee Bank details")
    public HumanResourceEmployeeBank createBank(@RequestBody CreateEmployeeBankDetailes createEmployeeBankDetailes) {
        return humanResourceEmployeeBankService.create(createEmployeeBankDetailes);
    }

    @PutMapping("/update-employee-bank/{bankId}")
    @ApiOperation("Update Employee Bank details")
    public HumanResourceEmployeeBank updateBank(@RequestBody CreateEmployeeBankDetailes updateBankContext, @PathVariable long bankId) {
        updateBankContext.setId(bankId);
        return humanResourceEmployeeBankService.update(updateBankContext);
    }

    @GetMapping("/all-employee-bank-details")
    @ApiOperation("Get all Employees Bank details")
    public Collection<HumanResourceEmployeeBank> getAllEmployeesBankDetails (){
        return humanResourceEmployeeBankService.findAll();
    }

    @PostMapping("/get-by_id-employee-bank/{bankId}")
    @ApiOperation("Get employee bank")
    public HumanResourceEmployeeBank getDepartment(@PathVariable long bankId) {
        return humanResourceEmployeeBankService.findById(bankId);
    }

    @PostMapping("/delete-employee-bank/{bankId}")
    @ApiOperation("Delete employee bank")
    public HumanResourceEmployeeBank delete(@PathVariable long bankId) {
        humanResourceEmployeeBankService.delete(bankId);
        return null;
    }
}
 