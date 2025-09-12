package com.edupack.Payroll.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.services.HumanResourcePayrollService;
import com.edupack.Payroll.context.services.commands.CreatePayroll;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.HumanResourcePayroll.api
 * @Date 28/09/2023
 */
@RestController
@Tag(name = "Human Resource Payroll")
@RequestMapping("/v1/hr/payroll")
public class HumanResourcePayrollController {
    private final HumanResourcePayrollService humanResourcePayrollService;
    public HumanResourcePayrollController(HumanResourcePayrollService humanResourcePayrollService) {
        this.humanResourcePayrollService = humanResourcePayrollService;
    }
    @PostMapping("/create-payroll")
    @Operation(summary = "Create HumanResourcePayroll")
    public HumanResourcePayroll createPayroll(@RequestBody CreatePayroll createPayroll) {
        return humanResourcePayrollService.create(createPayroll);
    }
    @PutMapping("/update-payroll/{payrollId}")
    @Operation(summary = "Update HumanResourcePayroll")
    public HumanResourcePayroll updatePayroll(@RequestBody CreatePayroll updatePayrollContext, @PathVariable Long payrollId) {
        updatePayrollContext.setId(payrollId);
        return humanResourcePayrollService.update(updatePayrollContext);
    }
    
    @GetMapping("/all-payrolls")
    @Operation(summary = "Get All Payrolls")
    public Collection<HumanResourcePayroll> getAllPayroll() {
        return  humanResourcePayrollService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-payrolls-pageable")
    @Operation(summary = "Get All Payroll Pageable")
    public Page<HumanResourcePayroll> getAllPageable(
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
        return  humanResourcePayrollService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }
    
    @Operation(summary = "Activate/Deactivate HumanResourcePayroll")
    @GetMapping("/activate-payroll/{payrollId}/{status}")
    public HumanResourcePayroll activatePayroll(
            @PathVariable("payrollId") Long payrollId,
            @PathVariable("status") boolean status) {
        return humanResourcePayrollService.activateOrDeactivate(payrollId, status);
    }
    
    @GetMapping("/get-payroll-by-id/{payrollId}")
    @Operation(summary = "Get HumanResourcePayroll by id")
    public HumanResourcePayroll getPayroll(@PathVariable Long payrollId) {
        return humanResourcePayrollService.findById(payrollId);
    }
    
    @DeleteMapping("/delete-payroll/{payrollId}")
    @Operation(summary = "Delete payroll by id")
    public void delete(@PathVariable Long payrollId){
        humanResourcePayrollService.delete(payrollId);
    }

    @DeleteMapping("/soft-delete-payroll/{payrollId}")
    @Operation(summary = "Delete payroll by id")
    public void softDelete(@PathVariable Long payrollId){
        humanResourcePayrollService.pseudoDelete(payrollId);
    }

}
