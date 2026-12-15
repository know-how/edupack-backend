package com.edupack.procurement.api;

import com.edupack.procurement.Model.ProcurementRequisitionHeader;
import com.edupack.procurement.Model.ProcurementRequisitionHistory;
import com.edupack.procurement.Model.ProcurementRequisitionLine;
import com.edupack.procurement.Model.ProcurementRequisitionStage;
import com.edupack.procurement.Model.ProcurementRequisitionStageApprover;
import com.edupack.procurement.services.RequisitionService;
import com.edupack.procurement.services.commands.AddRequisitionStageApproverCommand;
import com.edupack.procurement.services.commands.CreateRequisitionCommand;
import com.edupack.procurement.services.commands.CreateRequisitionStageCommand;
import com.edupack.procurement.services.commands.DecisionCommand;
import com.edupack.procurement.services.commands.RequisitionDecisionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Procurement")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementRequisitionController {

    private final RequisitionService requisitionService;

    @GetMapping("/requisitions")
    @Operation(summary = "List requisitions (pageable)")
    public Page<ProcurementRequisitionHeader> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return requisitionService.findAll(PageableSupport.build(page, size, sort));
    }

    @GetMapping("/requisitions/{id}")
    @Operation(summary = "Get a requisition")
    public ProcurementRequisitionHeader findById(@PathVariable Long id) {
        return requisitionService.findById(id);
    }

    @GetMapping("/requisitions/{id}/lines")
    @Operation(summary = "List requisition lines")
    public List<ProcurementRequisitionLine> findLines(@PathVariable Long id) {
        return requisitionService.findLines(id);
    }

    @PostMapping("/requisitions")
    @Operation(summary = "Create a requisition with lines")
    public ResponseEntity<ProcurementRequisitionHeader> create(
            @RequestBody CreateRequisitionCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requisitionService.create(command));
    }

    @GetMapping("/requisitions/{id}/history")
    @Operation(summary = "Requisition approval history")
    public List<ProcurementRequisitionHistory> history(@PathVariable Long id) {
        return requisitionService.history(id);
    }

    @PostMapping("/requisitions/{id}/approve")
    @Operation(summary = "Approve the current requisition approval stage")
    public ProcurementRequisitionHeader approve(@PathVariable Long id,
                                                @RequestBody(required = false) RequisitionDecisionCommand command) {
        return requisitionService.approve(id, command);
    }

    @PostMapping("/requisitions/{id}/reject")
    @Operation(summary = "Reject a requisition awaiting approval")
    public ProcurementRequisitionHeader reject(@PathVariable Long id,
                                               @RequestBody(required = false) RequisitionDecisionCommand command) {
        return requisitionService.reject(id, command);
    }

    @GetMapping("/requisition-stages")
    @Operation(summary = "List requisition approval stages")
    public List<ProcurementRequisitionStage> listStages() {
        return requisitionService.listStages();
    }

    @PostMapping("/requisition-stages")
    @Operation(summary = "Create a requisition approval stage")
    public ResponseEntity<ProcurementRequisitionStage> createStage(
            @RequestBody CreateRequisitionStageCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requisitionService.createStage(command));
    }

    @PutMapping("/requisition-stages/{id}")
    @Operation(summary = "Update a requisition approval stage")
    public ProcurementRequisitionStage updateStage(@PathVariable Long id,
                                                   @RequestBody CreateRequisitionStageCommand command) {
        return requisitionService.updateStage(id, command);
    }

    @DeleteMapping("/requisition-stages/{id}")
    @Operation(summary = "Delete a requisition approval stage")
    public ResponseEntity<Void> deleteStage(@PathVariable Long id) {
        requisitionService.deleteStage(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/requisition-stages/{id}/approvers")
    @Operation(summary = "Add an approver to a requisition stage")
    public ResponseEntity<ProcurementRequisitionStageApprover> addStageApprover(
            @PathVariable Long id,
            @RequestBody AddRequisitionStageApproverCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requisitionService.addStageApprover(id, command));
    }

    @GetMapping("/requisition-stages/{id}/approvers")
    @Operation(summary = "List approvers for a requisition stage")
    public List<ProcurementRequisitionStageApprover> listStageApprovers(@PathVariable Long id) {
        return requisitionService.listStageApprovers(id);
    }

    @PostMapping("/lines/{lineId}/approve")
    @Operation(summary = "Approve a requisition line")
    public ProcurementRequisitionLine approve(@PathVariable Long lineId,
                                              @RequestBody(required = false) DecisionCommand command) {
        return requisitionService.approveLine(lineId, command);
    }

    @PostMapping("/lines/{lineId}/reject")
    @Operation(summary = "Reject a requisition line")
    public ProcurementRequisitionLine reject(@PathVariable Long lineId,
                                             @RequestBody(required = false) DecisionCommand command) {
        return requisitionService.rejectLine(lineId, command);
    }

    @GetMapping("/lines/{lineId}/history")
    @Operation(summary = "List requisition line history")
    public List<ProcurementRequisitionHistory> findHistory(@PathVariable Long lineId) {
        return requisitionService.findHistory(lineId);
    }
}
