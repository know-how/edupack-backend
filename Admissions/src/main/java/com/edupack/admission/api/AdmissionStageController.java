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
    @ApiOperation("Create  admission approval stage Account")
    public AdmissionStage createStage(@RequestBody CreateStageCommand createStageContext) {
        System.out.println("createStageContext");
        return admissionStageService.create(createStageContext);
    }

    @GetMapping("/admission-stages-by-priority")
    @ApiOperation("Get Admission  approval by priority stages")
    public Page<AdmissionStage> getAll(@PageableDefault(sort = "priority") Pageable pageable,
                                       @RequestParam(required = false) String search) {
        return admissionStageService.findAll(pageable, search);
    }

    @GetMapping("/admission-stage/all")
    @ApiOperation("Get All  stages")
    public List<AdmissionStage> getAll() {
        return (List<AdmissionStage>) admissionStageService.findAll();
    }

    @PutMapping("/admission-update-stage/{stageId}")
    @ApiOperation("Update  approval stage")
    public AdmissionStage update(@RequestBody CreateStageCommand updateAdmissionStageContext, @PathVariable long stageId) {
        updateAdmissionStageContext.setId(stageId);
        return admissionStageService.update(updateAdmissionStageContext);
    }

    @GetMapping("/admission-stage-byId/{stageId}")
    @ApiOperation("Get a stage by Id")
    public AdmissionStage getStage(@PathVariable long stageId) {
        return admissionStageService.findById(stageId);
    }

    //Stage Approver
    @PostMapping("/admissition-add-stage-approver")
    @ApiOperation("Add  admission stage approver")
    public AdmissionStageApprover addApprover(@RequestBody CreateStageApprover createStageApproverContext) {
        return admissionStageApproverService.create(createStageApproverContext);
    }

    @PostMapping("/admissition-remove-stage-approver/{approver}")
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

    @GetMapping("/admission-get-student-history/{studentId}")
    @ApiOperation("Get student history")
    public Optional<AdmissionStageHistory> getStageHistory(@PathVariable long studentId){
        return admissionStageHistoryService.findByStudent(studentId);
    }

//    @GetMapping("/v1/admission-get-student-history/{studentId}")
//    @ApiOperation("Get student history")
//    public Collection<AdmissionStageHistory> getStageHistory(@PathVariable long studentId){
//        return admissionStageHistoryservice.findByStudent(studentId);
//    }
}
 