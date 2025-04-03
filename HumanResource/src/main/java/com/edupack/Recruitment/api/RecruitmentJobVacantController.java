package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentJobCategory;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.services.RecruitmentJobVacantService;
import com.edupack.Recruitment.context.services.commands.CreateVacant;
import com.edupack.Hr.context.services.HumanResourceDesignationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;


/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 20/2/2023
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentJobVacantController {
    /* Created by knowhow on 20/2/2023 */
    private final RecruitmentJobVacantService recruitmentJobVacantService;
    private final HumanResourceDesignationService humanResourceDesignationService;

    public RecruitmentJobVacantController(RecruitmentJobVacantService recruitmentJobVacantService, HumanResourceDesignationService humanResourceDesignationService) {
        this.recruitmentJobVacantService = recruitmentJobVacantService;
        this.humanResourceDesignationService = humanResourceDesignationService;
    }

    @PostMapping("/create-job-vacant")
    @Operation(summary = "Create Job vacant")
    public RecruitmentJobVacant createJobVacant(@RequestBody CreateVacant createVacant) {
        createVacant.setDepartmentRequest(false);
        return recruitmentJobVacantService.create(createVacant);
    }

    @PutMapping("/update-job-vacant/{vacantId}")
    @ApiOperation("Update job vacant")
    public RecruitmentJobVacant updateJobVacant(@RequestBody CreateVacant updateVacantContext, @PathVariable long vacantId) {
        updateVacantContext.setId(vacantId);
        return recruitmentJobVacantService.update(updateVacantContext);
    }

    @GetMapping("/all-job-vacancies")
    @Operation(summary = "Get all job vacancies")
    public Collection<RecruitmentJobVacant> getAllVacancies(){
        return recruitmentJobVacantService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-job-vacant-applicant")
    @Operation(summary = "Get all job vacant applicants")
    public Collection<RecruitmentJobVacant> getAllVacantApplicants(){
        return recruitmentJobVacantService.findAllAndDeletedIsFalse();
    }

    @Operation(summary = "Activate/Deactivate Job Vacant")
    @GetMapping("/activate-job-vacant/{jobVacantId}/{status}")
    public RecruitmentJobVacant activateJobVacant(
            @PathVariable("jobVacantId") Long jobVacantId,
            @PathVariable("status") boolean status) {
        return recruitmentJobVacantService.activateOrDeactivate(jobVacantId, status);
    }

    @DeleteMapping("/soft-delete-vacant/{vacantId}")
    @Operation(summary = "Delete vacant")
    public void softDelete(@PathVariable long vacantId) {
        recruitmentJobVacantService.pseudoDelete(vacantId);
    }

    @DeleteMapping("/delete-vacant/{vacantId}")
    @Operation(summary = "Permanently Delete vacant")
    public void delete(@PathVariable long vacantId) {
        recruitmentJobVacantService.delete(vacantId);
    }
}
 