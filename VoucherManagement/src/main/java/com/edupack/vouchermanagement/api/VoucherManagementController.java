package com.edupack.vouchermanagement.api;

import com.edupack.vouchermanagement.Model.Voucher;
import com.edupack.vouchermanagement.Model.VoucherAttachment;
import com.edupack.vouchermanagement.Model.VoucherBankChange;
import com.edupack.vouchermanagement.Model.VoucherClassification;
import com.edupack.vouchermanagement.Model.VoucherHistory;
import com.edupack.vouchermanagement.Model.VoucherStage;
import com.edupack.vouchermanagement.Model.VoucherStageApprover;
import com.edupack.vouchermanagement.Model.VoucherVirement;
import com.edupack.vouchermanagement.services.VoucherDashboard;
import com.edupack.vouchermanagement.services.VoucherService;
import com.edupack.vouchermanagement.services.VoucherSettingsService;
import com.edupack.vouchermanagement.services.VirementService;
import com.edupack.vouchermanagement.services.commands.AddVoucherAttachmentCommand;
import com.edupack.vouchermanagement.services.commands.AddVoucherStageApproverCommand;
import com.edupack.vouchermanagement.services.commands.BankChangeDecisionCommand;
import com.edupack.vouchermanagement.services.commands.CreateOrderVoucherCommand;
import com.edupack.vouchermanagement.services.commands.CreateVirementCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherClassificationCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherCommand;
import com.edupack.vouchermanagement.services.commands.CreateVoucherStageCommand;
import com.edupack.vouchermanagement.services.commands.PayVoucherCommand;
import com.edupack.vouchermanagement.services.commands.RequestVoucherBankChangeCommand;
import com.edupack.vouchermanagement.services.commands.UpdateVoucherStageCommand;
import com.edupack.vouchermanagement.services.commands.VirementDecisionCommand;
import com.edupack.vouchermanagement.services.commands.VoucherDecisionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
@Tag(name = "Voucher Management")
@RequestMapping("/v1/vouchers")
@RequiredArgsConstructor
public class VoucherManagementController {

    private final VoucherSettingsService voucherSettingsService;
    private final VoucherService voucherService;
    private final VirementService virementService;

    // ---------------------------------------------------------------- stages

    @GetMapping("/stages")
    @Operation(summary = "List voucher approval stages ordered by priority")
    public ResponseEntity<List<VoucherStage>> listStages() {
        return ResponseEntity.ok(voucherSettingsService.listStages());
    }

    @PostMapping("/stages")
    @Operation(summary = "Create a voucher approval stage")
    public ResponseEntity<VoucherStage> createStage(
            @Valid @RequestBody CreateVoucherStageCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voucherSettingsService.createStage(command));
    }

    @PutMapping("/stages/{id}")
    @Operation(summary = "Update a voucher approval stage")
    public ResponseEntity<VoucherStage> updateStage(@PathVariable Long id,
                                                    @Valid @RequestBody UpdateVoucherStageCommand command) {
        return ResponseEntity.ok(voucherSettingsService.updateStage(id, command));
    }

    @DeleteMapping("/stages/{id}")
    @Operation(summary = "Soft delete a voucher approval stage")
    public ResponseEntity<Void> deleteStage(@PathVariable Long id) {
        voucherSettingsService.deleteStage(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/stages/{id}/approvers")
    @Operation(summary = "Add an approver to a voucher stage")
    public ResponseEntity<VoucherStageApprover> addStageApprover(
            @PathVariable Long id,
            @Valid @RequestBody AddVoucherStageApproverCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voucherSettingsService.addApprover(id, command));
    }

    @GetMapping("/stages/{id}/approvers")
    @Operation(summary = "List approvers for a voucher stage")
    public ResponseEntity<List<VoucherStageApprover>> listStageApprovers(@PathVariable Long id) {
        return ResponseEntity.ok(voucherSettingsService.listApprovers(id));
    }

    // --------------------------------------------------------------- vouchers

    @GetMapping({"", "/"})
    @Operation(summary = "List vouchers (pageable, optional status and search filters)")
    public ResponseEntity<Page<Voucher>> listVouchers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        return ResponseEntity.ok(voucherService.list(buildPageable(page, size, sort), status, search));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a voucher by id")
    public ResponseEntity<Voucher> getVoucher(@PathVariable Long id) {
        return ResponseEntity.ok(voucherService.get(id));
    }

    @PostMapping("/direct")
    @Operation(summary = "Create a direct voucher and route it to the first approval stage")
    public ResponseEntity<Voucher> createDirect(@Valid @RequestBody CreateVoucherCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(voucherService.createDirect(command));
    }

    @PostMapping("/from-order")
    @Operation(summary = "Create an order voucher and route it to the first approval stage")
    public ResponseEntity<Voucher> createFromOrder(
            @Valid @RequestBody CreateOrderVoucherCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(voucherService.createFromOrder(command));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a voucher at its current stage or finalise it")
    public ResponseEntity<Voucher> approveVoucher(
            @PathVariable Long id,
            @RequestBody(required = false) VoucherDecisionCommand command,
            @RequestParam(required = false) String approver,
            @RequestParam(required = false) String comment) {
        VoucherDecisionCommand decision = resolveDecision(command, approver, comment);
        return ResponseEntity.ok(voucherService.approve(id, decision.approver(), decision.comment()));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject a pending voucher")
    public ResponseEntity<Voucher> rejectVoucher(
            @PathVariable Long id,
            @RequestBody(required = false) VoucherDecisionCommand command,
            @RequestParam(required = false) String approver,
            @RequestParam(required = false) String comment) {
        VoucherDecisionCommand decision = resolveDecision(command, approver, comment);
        return ResponseEntity.ok(voucherService.reject(id, decision.approver(), decision.comment()));
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "Pay an approved voucher and allocate a voucher number")
    public ResponseEntity<Voucher> payVoucher(@PathVariable Long id,
                                              @Valid @RequestBody PayVoucherCommand command) {
        return ResponseEntity.ok(voucherService.pay(id, command));
    }

    @PostMapping("/{id}/reverse")
    @Operation(summary = "Reverse an approved voucher")
    public ResponseEntity<Voucher> reverseVoucher(
            @PathVariable Long id,
            @RequestParam(defaultValue = "system") String actor) {
        return ResponseEntity.ok(voucherService.reverse(id, actor));
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Get the approval history of a voucher")
    public ResponseEntity<List<VoucherHistory>> voucherHistory(@PathVariable Long id) {
        return ResponseEntity.ok(voucherService.history(id));
    }

    @PostMapping("/{id}/attachments")
    @Operation(summary = "Attach a document reference to a voucher")
    public ResponseEntity<VoucherAttachment> addAttachment(
            @PathVariable Long id,
            @Valid @RequestBody AddVoucherAttachmentCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voucherService.addAttachment(id, command));
    }

    @GetMapping("/{id}/attachments")
    @Operation(summary = "List attachments for a voucher")
    public ResponseEntity<List<VoucherAttachment>> listAttachments(@PathVariable Long id) {
        return ResponseEntity.ok(voucherService.listAttachments(id));
    }

    // ----------------------------------------------------------- bank changes

    @PostMapping("/{id}/bank-changes")
    @Operation(summary = "Request a beneficiary bank account change for a voucher")
    public ResponseEntity<VoucherBankChange> requestBankChange(
            @PathVariable Long id,
            @Valid @RequestBody RequestVoucherBankChangeCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voucherService.requestBankChange(id, command));
    }

    @PostMapping("/bank-changes/{changeId}/approve")
    @Operation(summary = "Approve a bank account change and apply it to the voucher")
    public ResponseEntity<VoucherBankChange> approveBankChange(
            @PathVariable Long changeId,
            @RequestBody(required = false) BankChangeDecisionCommand command,
            @RequestParam(required = false) String approvedBy) {
        String resolvedApprovedBy = command != null && command.approvedBy() != null
                ? command.approvedBy() : approvedBy;
        return ResponseEntity.ok(voucherService.approveBankChange(changeId, resolvedApprovedBy));
    }

    @PostMapping("/bank-changes/{changeId}/reject")
    @Operation(summary = "Reject a bank account change")
    public ResponseEntity<VoucherBankChange> rejectBankChange(
            @PathVariable Long changeId,
            @RequestBody(required = false) BankChangeDecisionCommand command,
            @RequestParam(required = false) String approvedBy) {
        String resolvedApprovedBy = command != null && command.approvedBy() != null
                ? command.approvedBy() : approvedBy;
        return ResponseEntity.ok(voucherService.rejectBankChange(changeId, resolvedApprovedBy));
    }

    // -------------------------------------------------------------- virements

    @GetMapping("/virements")
    @Operation(summary = "List virements (optional status filter)")
    public ResponseEntity<List<VoucherVirement>> listVirements(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(virementService.list(status));
    }

    @PostMapping("/virements")
    @Operation(summary = "Create a pending virement")
    public ResponseEntity<VoucherVirement> createVirement(
            @Valid @RequestBody CreateVirementCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(virementService.create(command));
    }

    @PostMapping("/virements/{id}/approve")
    @Operation(summary = "Approve a pending virement")
    public ResponseEntity<VoucherVirement> approveVirement(
            @PathVariable Long id,
            @RequestBody(required = false) VirementDecisionCommand command,
            @RequestParam(required = false) String authorisedBy) {
        String resolvedAuthorisedBy = command != null && command.authorisedBy() != null
                ? command.authorisedBy() : authorisedBy;
        return ResponseEntity.ok(virementService.approve(id, resolvedAuthorisedBy));
    }

    @PostMapping("/virements/{id}/reject")
    @Operation(summary = "Reject a pending virement")
    public ResponseEntity<VoucherVirement> rejectVirement(
            @PathVariable Long id,
            @RequestBody(required = false) VirementDecisionCommand command,
            @RequestParam(required = false) String authorisedBy) {
        String resolvedAuthorisedBy = command != null && command.authorisedBy() != null
                ? command.authorisedBy() : authorisedBy;
        return ResponseEntity.ok(virementService.reject(id, resolvedAuthorisedBy));
    }

    // ------------------------------------------------- classifications / votes

    @GetMapping("/classifications")
    @Operation(summary = "List voucher classifications")
    public ResponseEntity<List<VoucherClassification>> listClassifications(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(voucherService.listClassifications(status));
    }

    @PostMapping("/classifications")
    @Operation(summary = "Create a voucher classification")
    public ResponseEntity<VoucherClassification> createClassification(
            @Valid @RequestBody CreateVoucherClassificationCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voucherService.createClassification(command));
    }

    // ------------------------------------------------------------- dashboard

    @GetMapping("/dashboard")
    @Operation(summary = "Voucher counts by status and total paid amount")
    public ResponseEntity<VoucherDashboard> dashboard() {
        return ResponseEntity.ok(voucherService.dashboard());
    }

    private VoucherDecisionCommand resolveDecision(VoucherDecisionCommand body,
                                                   String approver,
                                                   String comment) {
        String resolvedApprover = body != null && body.approver() != null
                ? body.approver() : approver;
        String resolvedComment = body != null && body.comment() != null
                ? body.comment() : comment;
        return new VoucherDecisionCommand(resolvedApprover, resolvedComment);
    }

    private Pageable buildPageable(int page, int size, String[] sort) {
        if (sort == null || sort.length == 0) {
            return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        }
        Sort sorting = Sort.by(Sort.Direction.fromString(sort.length > 1 ? sort[1] : "asc"), sort[0]);
        for (int i = 2; i + 1 < sort.length; i += 2) {
            sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
        }
        return PageRequest.of(page, size, sorting);
    }
}
