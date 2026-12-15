package com.edupack.procurement.api;

import com.edupack.procurement.Model.ProcurementRfqHeader;
import com.edupack.procurement.Model.ProcurementRfqHistory;
import com.edupack.procurement.Model.ProcurementRfqLine;
import com.edupack.procurement.Model.ProcurementRfqResponse;
import com.edupack.procurement.Model.ProcurementRfqStage;
import com.edupack.procurement.Model.ProcurementRfqStageApprover;
import com.edupack.procurement.services.RfqService;
import com.edupack.procurement.services.commands.AddRfqStageApproverCommand;
import com.edupack.procurement.services.commands.CreateRfqCommand;
import com.edupack.procurement.services.commands.CreateRfqResponseCommand;
import com.edupack.procurement.services.commands.CreateRfqStageCommand;
import com.edupack.procurement.services.commands.RfqDecisionCommand;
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
public class ProcurementRfqController {

    private final RfqService rfqService;

    @GetMapping("/rfqs")
    @Operation(summary = "List RFQs (pageable)")
    public Page<ProcurementRfqHeader> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return rfqService.findAll(PageableSupport.build(page, size, sort));
    }

    @GetMapping("/rfqs/{id}")
    @Operation(summary = "Get an RFQ")
    public ProcurementRfqHeader findById(@PathVariable Long id) {
        return rfqService.findById(id);
    }

    @GetMapping("/rfqs/{id}/lines")
    @Operation(summary = "List RFQ lines")
    public List<ProcurementRfqLine> findLines(@PathVariable Long id) {
        return rfqService.findLines(id);
    }

    @GetMapping("/rfqs/{id}/responses")
    @Operation(summary = "List RFQ responses")
    public List<ProcurementRfqResponse> findResponses(@PathVariable Long id) {
        return rfqService.findResponses(id);
    }

    @PostMapping("/rfqs")
    @Operation(summary = "Create an RFQ from requisition lines")
    public ResponseEntity<ProcurementRfqHeader> create(@RequestBody CreateRfqCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rfqService.create(command));
    }

    @PostMapping("/rfqs/{id}/responses")
    @Operation(summary = "Record an RFQ response")
    public ResponseEntity<ProcurementRfqResponse> addResponse(
            @PathVariable Long id,
            @RequestBody CreateRfqResponseCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rfqService.addResponse(id, command));
    }

    @PostMapping("/rfqs/{id}/close")
    @Operation(summary = "Close an RFQ")
    public ProcurementRfqHeader close(@PathVariable Long id) {
        return rfqService.close(id);
    }

    @GetMapping("/rfqs/{id}/history")
    @Operation(summary = "RFQ approval history")
    public List<ProcurementRfqHistory> history(@PathVariable Long id) {
        return rfqService.history(id);
    }

    @PostMapping("/rfqs/{id}/approve")
    @Operation(summary = "Approve the current RFQ approval stage")
    public ProcurementRfqHeader approve(@PathVariable Long id,
                                        @RequestBody(required = false) RfqDecisionCommand command) {
        return rfqService.approve(id, command);
    }

    @PostMapping("/rfqs/{id}/reject")
    @Operation(summary = "Reject an RFQ awaiting approval")
    public ProcurementRfqHeader reject(@PathVariable Long id,
                                       @RequestBody(required = false) RfqDecisionCommand command) {
        return rfqService.reject(id, command);
    }

    @GetMapping("/rfq-stages")
    @Operation(summary = "List RFQ approval stages")
    public List<ProcurementRfqStage> listStages() {
        return rfqService.listStages();
    }

    @PostMapping("/rfq-stages")
    @Operation(summary = "Create an RFQ approval stage")
    public ResponseEntity<ProcurementRfqStage> createStage(@RequestBody CreateRfqStageCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rfqService.createStage(command));
    }

    @PutMapping("/rfq-stages/{id}")
    @Operation(summary = "Update an RFQ approval stage")
    public ProcurementRfqStage updateStage(@PathVariable Long id,
                                           @RequestBody CreateRfqStageCommand command) {
        return rfqService.updateStage(id, command);
    }

    @DeleteMapping("/rfq-stages/{id}")
    @Operation(summary = "Delete an RFQ approval stage")
    public ResponseEntity<Void> deleteStage(@PathVariable Long id) {
        rfqService.deleteStage(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/rfq-stages/{id}/approvers")
    @Operation(summary = "Add an approver to an RFQ stage")
    public ResponseEntity<ProcurementRfqStageApprover> addStageApprover(
            @PathVariable Long id,
            @RequestBody AddRfqStageApproverCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rfqService.addStageApprover(id, command));
    }

    @GetMapping("/rfq-stages/{id}/approvers")
    @Operation(summary = "List approvers for an RFQ stage")
    public List<ProcurementRfqStageApprover> listStageApprovers(@PathVariable Long id) {
        return rfqService.listStageApprovers(id);
    }
}
