package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollContributionType;
import com.edupack.Payroll.context.services.HumanResourcePayrollContributionTypeService;
import com.edupack.Payroll.context.services.commands.CreateContributionType;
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
public class HumanResourcePayrollContributionTypeController {
    private final HumanResourcePayrollContributionTypeService contributionTypeService;
    public HumanResourcePayrollContributionTypeController(HumanResourcePayrollContributionTypeService contributionTypeService) {
        this.contributionTypeService = contributionTypeService;
    }
    
    @PostMapping("/create-contribution-type")
    @Operation(summary = "Create Contribution Type")
    public HumanResourcePayrollContributionType createContributionType(@RequestBody CreateContributionType createContributionType) {
        return contributionTypeService.create(createContributionType);
    }
    
    @PutMapping("/update-contribution-type/{contributionTypeId}")
    @Operation(summary = "Update Contribution Type")
    public HumanResourcePayrollContributionType updateContributionType(@RequestBody CreateContributionType updateContributionTypeContext, @PathVariable Long contributionTypeId) {
        updateContributionTypeContext.setId(contributionTypeId);
        return  contributionTypeService.update(updateContributionTypeContext);
    }
    @GetMapping("/all-contribution-types")
    @Operation(summary = "Get All Contribution Types")
    public Collection<HumanResourcePayrollContributionType> getAllContributionType() {
        return contributionTypeService.findAllAndDeletedIsFalse();
    }
    @GetMapping("/get-contribution-type-by-id/{contributionTypeId}")
    @Operation(summary = "Get Contribution Type by id")
    public HumanResourcePayrollContributionType getContributionType(@PathVariable Long contributionTypeId) {
        return  contributionTypeService.findById(contributionTypeId);
    }
    @DeleteMapping("/delete-contribution-type/{contributionTypeId}")
    @Operation(summary = "Delete contribution type by id")
    public void delete(@PathVariable Long contributionTypeId){
        contributionTypeService.delete(contributionTypeId);
    }

}
