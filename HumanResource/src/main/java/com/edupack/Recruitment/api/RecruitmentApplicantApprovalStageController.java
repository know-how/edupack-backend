package com.edupack.Recruitment.api;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.services.RecruitmentApplicantApprovalStageService;
import com.edupack.Recruitment.context.services.commands.StagePriorityCommand;
import com.edupack.commons.jpa.commands.CreateStage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.com.edupack.projects.api
 * @Date 5/3/2023
 */
@RestController
@Tag(name = "Human Resource Recruitment")
@RequestMapping("/v1/hr/recruitment")
public class RecruitmentApplicantApprovalStageController {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantApprovalStageService recruitmentApplicantApprovalStageService;

    public RecruitmentApplicantApprovalStageController(RecruitmentApplicantApprovalStageService recruitmentApplicantApprovalStageService) {
        this.recruitmentApplicantApprovalStageService = recruitmentApplicantApprovalStageService;
    }

    @PostMapping("/create-applicant-approval-stage")
    @Operation(summary = "Create Job applicant approval stage")
    public RecruitmentApplicantApprovalStage createApplicantStage(@RequestBody CreateStage createStage) {
        return recruitmentApplicantApprovalStageService.create(createStage);
    }

    @PutMapping("/update-applicant-approval-stage/{stageId}")
    @Operation(summary = "Update Job applicant approval stage")
    public RecruitmentApplicantApprovalStage updateApplicantStage(@RequestBody CreateStage updateStageContext, @PathVariable long stageId) {
        updateStageContext.setId(stageId);
        return recruitmentApplicantApprovalStageService.update(updateStageContext);
    }

    @PostMapping("/set-applicant-approval-stage-priority")
    @Operation(summary = "Set Job applicant approval stage")
    public List<RecruitmentApplicantApprovalStage> setApplicantStagePriority(
            @RequestBody List<StagePriorityCommand> priority) {
        return recruitmentApplicantApprovalStageService.setPriorities(priority);
    }

    @GetMapping("/get-all-recruitment-approval-stages")
    @Operation(summary = "Get all Job applicant approval stage")
    public Collection<RecruitmentApplicantApprovalStage> getAllRecruitmentApprovalStages(){
        return recruitmentApplicantApprovalStageService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-recruitment-approval-stages-pageable")
    @Operation(summary = "Get All Recruitment Approval Stages Pageable")
    public Page<RecruitmentApplicantApprovalStage> getAllRecruitmentApprovalStagesPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        if (sort.length > 2) {
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  recruitmentApplicantApprovalStageService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @GetMapping("/get-applicant-approval-stage-by-id/{stageId}")
    @Operation(summary = "Get Recruitment Approval Stage by ID")
    public RecruitmentApplicantApprovalStage getApplicantApprovalStageById(@PathVariable long stageId) {
        return recruitmentApplicantApprovalStageService.findById(stageId);
    }

    @GetMapping("/get-all-recruitment-stages-by-priority")
    @Operation(summary = "Get Recruitment Approval Stages by priority stages")
    public Page<RecruitmentApplicantApprovalStage> getAll(@PageableDefault(sort = "priority") Pageable pageable,
                                                          @RequestParam(required = false) String search) {
        return recruitmentApplicantApprovalStageService.findAll(pageable, search);
    }

    @GetMapping("/get-final-recruitment-stage-by-priority")
    @Operation(summary = "Get Recruitment Approval Stages by priority stages")
    public RecruitmentApplicantApprovalStage getFinalStage() {
        return recruitmentApplicantApprovalStageService.getFinalStage();
    }

    @Operation(summary = "Activate/Deactivate Recruitment Approval stage")
    @GetMapping("/activate-recruitment-approval-stage/{stageId}/{status}")
    public RecruitmentApplicantApprovalStage activateRecruitmentApprovalStage(
            @PathVariable("stageId") Long stageId,
            @PathVariable("status") boolean status) {
        return recruitmentApplicantApprovalStageService.activateOrDeactivate(stageId, status);
    }

    @DeleteMapping("/delete-approval-stage/{stageId}")
    @Operation(summary = "Permanently Delete stage")
    public void delete(@PathVariable long stageId) {
        recruitmentApplicantApprovalStageService.delete(stageId);
    }

    @DeleteMapping("/soft-delete-recruitment-approval-stage/{stageId}")
    @Operation(summary = "Delete applicant approval stage")
    public void softDelete(@PathVariable long stageId) {
        recruitmentApplicantApprovalStageService.pseudoDelete(stageId);
    }
}
