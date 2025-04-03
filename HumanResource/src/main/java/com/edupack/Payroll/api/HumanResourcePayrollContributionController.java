package com.edupack.Payroll.api;

import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.services.HumanResourcePayrollContributionService;
import com.edupack.Payroll.context.services.commands.CreateContribution;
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
public class HumanResourcePayrollContributionController {
    private final HumanResourcePayrollContributionService contributionService;
    public HumanResourcePayrollContributionController(HumanResourcePayrollContributionService contributionService) {
        this.contributionService = contributionService;
    }
    
    @PostMapping("/create-contribution")
    @Operation(summary = "Create HumanResourcePayrollContribution")
    public HumanResourcePayrollContribution createContribution(@RequestBody CreateContribution createContribution) {
        return contributionService.create(createContribution);
    }
    @PutMapping("/update-contribution/{contributionId}")
    @Operation(summary = "Update HumanResourcePayrollContribution")
    public HumanResourcePayrollContribution updateContribution(@RequestBody CreateContribution updateContributionContext, @PathVariable Long contributionId) {
        updateContributionContext.setId(contributionId);
        return contributionService.update(updateContributionContext);
    }
    @GetMapping("/all-contributions")
    @Operation(summary = "Get All Contributions")
    public Collection<HumanResourcePayrollContribution> getAllContribution() {
        return contributionService.findAllAndDeletedIsFalse();
    }
    @GetMapping("/get-contribution-by-id/{contributionId}")
    @Operation(summary = "Get HumanResourcePayrollContribution by id")
    public HumanResourcePayrollContribution getContribution(@PathVariable Long contributionId) {
        return contributionService.findById(contributionId);
    }
    @DeleteMapping("/delete-contribution/{contributionId}")
    @Operation(summary = "Delete contribution by id")
    public void delete(@PathVariable Long contributionId){
        contributionService.delete(contributionId);
    }

}
