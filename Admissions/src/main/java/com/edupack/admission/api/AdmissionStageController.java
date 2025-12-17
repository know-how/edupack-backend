package com.edupack.admission.api;

import com.edupack.admission.services.AdmissionStageApproverService;
import com.edupack.admission.services.AdmissionStageHistoryService;
import com.edupack.admission.services.AdmissionStageService;
import com.edupack.admission.services.commands.CreateStageApprover;
import com.edupack.admission.services.commands.CreateStageCommand;
import com.edupack.admission.Models.AdmissionStage;
import com.edupack.admission.Models.AdmissionStageApprover;
import com.edupack.admission.Models.AdmissionStageHistory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 11/11/2022
 */

@RestController
@Tag(name = "Admission")
@RequestMapping("/v1/admission")
public class AdmissionStageController {
    /* Created by knowhow on 11/11/2022 */
    public final AdmissionStageService admissionStageService;
    public final AdmissionStageApproverService admissionStageApproverService;
    public final AdmissionStageHistoryService admissionStageHistoryService;

    public AdmissionStageController(AdmissionStageService admissionStageService,
                                    AdmissionStageApproverService admissionStageApproverService,
                                    AdmissionStageHistoryService admissionStageHistoryService) {
        this.admissionStageService = admissionStageService;
        this.admissionStageApproverService = admissionStageApproverService;
        this.admissionStageHistoryService = admissionStageHistoryService;
    }

    @PostMapping("/admission-create-stage")
    @Operation(summary = "Create  admission approval stage Account")
    public AdmissionStage createStage(@RequestBody CreateStageCommand createStageContext) {
        return admissionStageService.create(createStageContext);
    }

    @GetMapping("/admission-stages-by-priority")
    @Operation(summary = "Get Admission  approval by priority stages")
    public Page<AdmissionStage> getAll(@PageableDefault(sort = "priority") Pageable pageable,
                                       @RequestParam(required = false) String search) {
        return admissionStageService.findAll(pageable, search);
    }

    @GetMapping("/admission-stage/all")
    @Operation(summary = "Get All  stages")
    public List<AdmissionStage> getAll() {
        return (List<AdmissionStage>) admissionStageService.findAll();
    }

    @PutMapping("/admission-update-stage/{stageId}")
    @Operation(summary = "Update  approval stage")
    public AdmissionStage update(@RequestBody CreateStageCommand updateAdmissionStageContext, @PathVariable long stageId) {
        updateAdmissionStageContext.setId(stageId);
        return admissionStageService.update(updateAdmissionStageContext);
    }

    @GetMapping("/admission-stage-byId/{stageId}")
    @Operation(summary = "Get a stage by Id")
    public AdmissionStage getStage(@PathVariable long stageId) {
        return admissionStageService.findById(stageId);
    }

    //Stage Approver
    @PostMapping("/admissition-add-stage-approver")
    @Operation(summary = "Add  admission stage approver")
    public AdmissionStageApprover addApprover(@RequestBody CreateStageApprover createStageApproverContext) {
        return admissionStageApproverService.create(createStageApproverContext);
    }

    @PostMapping("/admissition-remove-stage-approver/{approver}")
    @Operation(summary = "Remove  admission stage approver Account")
    public void removeApprover(@PathVariable long approver) {
        admissionStageApproverService.delete(approver);
    }

    //History
//    @PostMapping("/v1/admissition-add-stage-history")
//    @Operation(summary = "Create  admission stage history")
//    public AdmissionStageApprover createHistory(@RequestBody CreateStageHistory createStageHistoryContext) {
//        return admissionStageHistoryservice.create(createStageHistoryContext);
//    }

    @GetMapping("/admission-get-student-history/{studentId}")
    @Operation(summary = "Get student history")
    public AdmissionStageHistory getStageHistory(@PathVariable long studentId){
        return admissionStageHistoryService.findByStudent(studentId);
    }

//    @GetMapping("/v1/admission-get-student-history/{studentId}")
//    @Operation(summary = "Get student history")
//    public Collection<AdmissionStageHistory> getStageHistory(@PathVariable long studentId){
//        return admissionStageHistoryservice.findByStudent(studentId);
//    }
}
 