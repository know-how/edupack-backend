//package com.edupack.Payroll.api;
//
//import com.edupack.Payroll.context.Models.HumanResourcePayrollContributionType;
//import com.edupack.Payroll.context.Models.HumanResourcePayrollDeductionType;
//import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionTypeService;
//import com.edupack.Payroll.context.services.commands.CreateDeductionType;
//import com.edupack.internalaudit.ListenersAnnotation.ListenForAction;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Collection;
//
///**
// * @Author : Knowleldge Kwaramba
// * @Project : edupack-backend
// * @Package : com.edupack.Payroll.api
// * @DATE : 01/23/2025
// */
//@RestController
//@Tag(name = "Human Resource Payroll")
//@RequestMapping("/v1/hr/payroll")
//public class HumanResourcePayrollDeductionTypeController {
//    private final HumanResourcePayrollDeductionTypeService deductionTypeService;
//    public HumanResourcePayrollDeductionTypeController(HumanResourcePayrollDeductionTypeService deductionTypeService) {
//        this.deductionTypeService = deductionTypeService;
//    }
//
//    @PostMapping("/create-deduction-type")
//    @Operation(summary = "Create Deduction Type")
//    public HumanResourcePayrollDeductionType createDeductionType(@RequestBody CreateDeductionType createDeductionType) {
//        return deductionTypeService.create(createDeductionType);
//    }
//
//    @PutMapping("/update-deduction-type/{deductionTypeId}")
//    @Operation(summary = "Update Deduction Type")
//    public HumanResourcePayrollDeductionType updateDeductionType(@RequestBody CreateDeductionType updateDeductionTypeContext, @PathVariable Long deductionTypeId) {
//        updateDeductionTypeContext.setId(deductionTypeId);
//        return deductionTypeService.update(updateDeductionTypeContext);
//    }
//
//    @GetMapping("/all-deduction-types")
//    @Operation(summary = "Get All Deduction Types")
//    public Collection<HumanResourcePayrollDeductionType> getAllDeductionType() {
//        return  deductionTypeService.findAllAndDeletedIsFalse();
//    }
//
//    @GetMapping("/all-payroll-deduction-types-pageable")
//    @Operation(summary = "Get All Deduction Type Pageable")
//    @ListenForAction(module = "Payroll", action = "Get All Deductions Type Pageable")
//    public Page<HumanResourcePayrollDeductionType> getAllPageableTypes(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "") String searchQuery,
//            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
//    ) {
//        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
//        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
//            for (int i = 2; i < sort.length; i += 2) {
//                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
//            }
//        }
//
//        Pageable pageable = PageRequest.of(page, size, sorting);
//        return  deductionTypeService.findAllAndDeletedIsFalse(pageable, searchQuery);
//    }
//
//    @GetMapping("/get-deduction-type-by-id/{deductionTypeId}")
//    @Operation(summary = "Get Deduction Type by id")
//    public HumanResourcePayrollDeductionType getDeductionType(@PathVariable Long deductionTypeId) {
//        return deductionTypeService.findById(deductionTypeId);
//    }
//
//    @DeleteMapping("/soft-delete-deduction-type/{payRateId}")
//    @Operation(summary = "Delete deduction by id")
//    @ListenForAction(module = "Payroll", action = "Soft Delete Deduction Type")
//    public void softDelete(@PathVariable Long payRateId){
//        deductionTypeService.pseudoDelete(payRateId);
//    }
//
//    @DeleteMapping("/delete-deduction-type/{deductionTypeId}")
//    @Operation(summary = "Delete deduction type by id")
//    public void delete(@PathVariable Long deductionTypeId){
//        deductionTypeService.delete(deductionTypeId);
//    }
//
//}
