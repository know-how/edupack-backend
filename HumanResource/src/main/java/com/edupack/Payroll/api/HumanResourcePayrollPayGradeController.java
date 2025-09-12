package com.edupack.Payroll.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayGrade;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayGradeService;
import com.edupack.Payroll.context.services.commands.CreatePayGrade;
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
public class HumanResourcePayrollPayGradeController {
    private final HumanResourcePayrollPayGradeService humanResourcePayrollpayGradeService;
    public HumanResourcePayrollPayGradeController(HumanResourcePayrollPayGradeService humanResourcePayrollpayGradeService) {
        this.humanResourcePayrollpayGradeService = humanResourcePayrollpayGradeService;
    }
    @PostMapping("/create-pay-grade")
    @Operation(summary = "Create Pay Grade")
    public HumanResourcePayrollPayGrade createPayGrade(@RequestBody CreatePayGrade createPayGrade) {
        return humanResourcePayrollpayGradeService.create(createPayGrade);
    }
    @PutMapping("/update-pay-grade/{payGradeId}")
    @Operation(summary = "Update Pay Grade")
    public HumanResourcePayrollPayGrade updatePayGrade(@RequestBody CreatePayGrade updatePayGradeContext, @PathVariable Long payGradeId) {
        updatePayGradeContext.setId(payGradeId);
        return humanResourcePayrollpayGradeService.update(updatePayGradeContext);
    }
    @GetMapping("/all-pay-grades")
    @Operation(summary = "Get all Pay Grades")
    public Collection<HumanResourcePayrollPayGrade> getAllPayGrade() {
        return humanResourcePayrollpayGradeService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-pay-grades-pageable")
    @Operation(summary = "Get All Payroll Pay Grades Pageable")
    public Page<HumanResourcePayrollPayGrade> getAllPageable(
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
        return  humanResourcePayrollpayGradeService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Pay Grade")
    @GetMapping("/activate-pay-grade/{payGradeId}/{status}")
    public HumanResourcePayrollPayGrade activatePayGrade(
            @PathVariable("payGradeId") Long payGradeId,
            @PathVariable("status") boolean status) {
        return humanResourcePayrollpayGradeService.activateOrDeactivate(payGradeId, status);
    }
    @GetMapping("/get-pay-grade-by-id/{payGradeId}")
    @Operation(summary = "Get Pay Grade by id")
    public HumanResourcePayrollPayGrade getPayGrade(@PathVariable Long payGradeId) {
        return humanResourcePayrollpayGradeService.findById(payGradeId);
    }

    @DeleteMapping("/soft-delete-pay-grade/{payGradeId}")
    @Operation(summary = "Delete pay grade by id")
    public void softDelete(@PathVariable Long payGradeId){
        humanResourcePayrollpayGradeService.pseudoDelete(payGradeId);
    }

    @DeleteMapping("/delete-pay-grade/{payGradeId}")
    @Operation(summary = "Delete pay grade by id")
    public void delete(@PathVariable Long payGradeId){
        humanResourcePayrollpayGradeService.delete(payGradeId);
    }

}
