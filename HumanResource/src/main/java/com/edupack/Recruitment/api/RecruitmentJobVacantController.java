package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.services.RecruitmentJobVacantService;
import com.edupack.Recruitment.context.services.commands.CreateVacant;
import com.edupack.Hr.context.services.HumanResourceDesignationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;


/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 20/2/2023
 */
@RestController
@Api("Human Resource Recruitment")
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
    @ApiOperation("Create Job vacant")
    public RecruitmentJobVacant createJobVacant(@RequestBody CreateVacant createVacant) {
//    public RecruitmentJobVacant createJobVacant(@ModelAttribute CreateVacant createVacant) {
        createVacant.setDepart_request(false);
        return recruitmentJobVacantService.create(createVacant);
    }

    @PutMapping("/update-job-vacant/{vacantId}")
    @ApiOperation("Update job vacant")
    public RecruitmentJobVacant updateJobVacant(@RequestBody CreateVacant updateVacantContext, @PathVariable long vacantId) {
        updateVacantContext.setId(vacantId);
        return recruitmentJobVacantService.update(updateVacantContext);
    }

    @GetMapping("/all-job-vacant")
    @ApiOperation("Get all job vacant")
    public Collection<RecruitmentJobVacant> getAllVacancies(){
        return recruitmentJobVacantService.findAll();
    }

    @DeleteMapping("/soft-delete-vacant/{vacantId}")
    @ApiOperation("Delete vacant")
    public RecruitmentJobVacant softDelete(@PathVariable long vacantId) {
        recruitmentJobVacantService.pseudoDelete(vacantId);
        return null;
    }

    @DeleteMapping("/delete-vacant/{vacantId}")
    @ApiOperation("Permanently Delete vacant")
    public RecruitmentJobVacant delete(@PathVariable long vacantId) {
        recruitmentJobVacantService.delete(vacantId);
        return null;
    }
}
 