//package com.edupack.Payroll.api;
//
//import com.edupack.Payroll.context.Models.HumanResourcePayrollContributionType;
//import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
//import com.edupack.Payroll.context.services.HumanResourcePayrollContributionTypeService;
//import com.edupack.Payroll.context.services.commands.CreateContributionType;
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
//public class HumanResourcePayrollContributionTypeController {
//    private final HumanResourcePayrollContributionTypeService contributionTypeService;
//    public HumanResourcePayrollContributionTypeController(HumanResourcePayrollContributionTypeService contributionTypeService) {
//        this.contributionTypeService = contributionTypeService;
//    }
//
//    @PostMapping("/create-contribution-type")
//    @Operation(summary = "Create Contribution Type")
//    public HumanResourcePayrollContributionType createContributionType(@RequestBody CreateContributionType createContributionType) {
//        return contributionTypeService.create(createContributionType);
//    }
//
//    @PutMapping("/update-contribution-type/{contributionTypeId}")
//    @Operation(summary = "Update Contribution Type")
//    public HumanResourcePayrollContributionType updateContributionType(@RequestBody CreateContributionType updateContributionTypeContext, @PathVariable Long contributionTypeId) {
//        updateContributionTypeContext.setId(contributionTypeId);
//        return  contributionTypeService.update(updateContributionTypeContext);
//    }
//    @GetMapping("/all-contribution-types")
//    @Operation(summary = "Get All Contribution Types")
//    public Collection<HumanResourcePayrollContributionType> getAllContributionType() {
//        return contributionTypeService.findAllAndDeletedIsFalse();
//    }
//
//    @GetMapping("/all-payroll-contribution-types-pageable")
//    @Operation(summary = "Get All Contributions Type Pageable")
//    @ListenForAction(module = "Payroll", action = "Get All Contributions Type Pageable")
//    public Page<HumanResourcePayrollContributionType> getAllPageableTypes(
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
//        return  contributionTypeService.findAllAndDeletedIsFalse(pageable, searchQuery);
//    }
//
//    @GetMapping("/get-contribution-type-by-id/{contributionTypeId}")
//    @Operation(summary = "Get Contribution Type by id")
//    public HumanResourcePayrollContributionType getContributionType(@PathVariable Long contributionTypeId) {
//        return  contributionTypeService.findById(contributionTypeId);
//    }
//
//    @DeleteMapping("/soft-delete-contribution-type/{payRateId}")
//    @Operation(summary = "Delete contribution by id")
//    @ListenForAction(module = "Payroll", action = "Soft Delete Contribution Type")
//    public void softDelete(@PathVariable Long payRateId){
//        contributionTypeService.pseudoDelete(payRateId);
//    }
//
//    @DeleteMapping("/delete-contribution-type/{contributionTypeId}")
//    @Operation(summary = "Delete contribution type by id")
//    public void delete(@PathVariable Long contributionTypeId){
//        contributionTypeService.delete(contributionTypeId);
//    }
//
//}
