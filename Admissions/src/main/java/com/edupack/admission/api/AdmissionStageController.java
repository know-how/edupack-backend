package com.edupack.admission.api;

import com.edupack.admission.services.AdmissionStageApproverService;
import com.edupack.admission.services.AdmissionStageHistoryService;
import com.edupack.admission.services.AdmissionStageService;
import com.edupack.admission.services.commands.CreateStageApprover;
import com.edupack.admission.services.commands.CreateStageCommand;
import com.edupack.admission.Models.AdmissionStage;
import com.edupack.admission.Models.AdmissionStageApprover;
import com.edupack.admission.Models.AdmissionStageHistory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.ApiControllers
 * @Date 11/11/2022
 */

@RestController
@Api(tags = "Admission Approval Stages Management")
@RequestMapping("/v1/admission-stage-management")
public class AdmissionStageController {
    /* Created by knowhow on 11/11/2022 */
    public final AdmissionStageService admissionStageService;
    public final AdmissionStageApproverService admissionStageApproverService;
    public final AdmissionStageHistoryService admissionStageHistoryservice;

    public AdmissionStageController(AdmissionStageService admissionStageService,
                                    AdmissionStageApproverService admissionStageApproverService,
                                    AdmissionStageHistoryService admissionStageHistoryservice) {
        this.admissionStageService = admissionStageService;
        this.admissionStageApproverService = admissionStageApproverService;
        this.admissionStageHistoryservice = admissionStageHistoryservice;
    }

    @GetMapping("/v1/admission-stages")
    @ApiOperation("Get Admission  approval by priority stages")
    public Page<AdmissionStage> getAll(@PageableDefault(sort = "priority") Pageable pageable,
                                       @RequestParam(required = false) String search) {
        return admissionStageService.findAll(pageable, search);
    }

    @GetMapping("/v1/admission-stage/all")
    @ApiOperation("Get All  stages")
    public List<AdmissionStage> getAll() {
        return (List<AdmissionStage>) admissionStageService.findAll();
    }

    @PostMapping("/v1/admissition-create-stage")
    @ApiOperation("Create  admission approval stage Account")
    public AdmissionStage create(@RequestBody CreateStageCommand createStageContext) {
        return admissionStageService.create(createStageContext);
    }

    @PutMapping("/v1/admission-update-stage/{stageId}")
    @ApiOperation("Update  approval stage")
    public AdmissionStage update(@RequestBody CreateStageCommand updateAdmissionStageContext, @PathVariable long stageId) {
        updateAdmissionStageContext.setId(stageId);
        return admissionStageService.update(updateAdmissionStageContext);
    }

    @GetMapping("/v1/admission-stage-byId/{stageId}")
    @ApiOperation("Get a stage by Id")
    public AdmissionStage getStage(@PathVariable long stageId) {
        return admissionStageService.findById(stageId);
    }

    //Stage Approver
    @PostMapping("/v1/admissition-add-stage-approver")
    @ApiOperation("Add  admission stage approver")
    public AdmissionStageApprover addApprover(@RequestBody CreateStageApprover createStageApproverContext) {
        return admissionStageApproverService.create(createStageApproverContext);
    }

    @PostMapping("/v1/admissition-remove-stage-approver/{approver}")
    @ApiOperation("Remove  admission stage approver Account")
    public void removeApprover(@PathVariable long approver) {
        admissionStageApproverService.delete(approver);
    }

    //History
//    @PostMapping("/v1/admissition-add-stage-history")
//    @ApiOperation("Create  admission stage history")
//    public AdmissionStageApprover createHistory(@RequestBody CreateStageHistory createStageHistoryContext) {
//        return admissionStageHistoryservice.create(createStageHistoryContext);
//    }

    @GetMapping("/v1/admission-get-student-history/{studentId}")
    @ApiOperation("Get student history")
    public Optional<AdmissionStageHistory> getStageHistory(@PathVariable long studentId){
        return admissionStageHistoryservice.findByStudent(studentId);
    }

//    @GetMapping("/v1/admission-get-student-history/{studentId}")
//    @ApiOperation("Get student history")
//    public Collection<AdmissionStageHistory> getStageHistory(@PathVariable long studentId){
//        return admissionStageHistoryservice.findByStudent(studentId);
//    }
}
 