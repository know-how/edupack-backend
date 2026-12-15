package com.edupack.paymentplan.api;

import com.edupack.paymentplan.Model.PaymentPlan;
import com.edupack.paymentplan.Model.PaymentPlanConfig;
import com.edupack.paymentplan.Model.PaymentPlanMessageTemplate;
import com.edupack.paymentplan.Model.PaymentPlanNotice;
import com.edupack.paymentplan.Model.PaymentPlanPayment;
import com.edupack.paymentplan.Model.PaymentPlanReversal;
import com.edupack.paymentplan.Model.PaymentPlanTariff;
import com.edupack.paymentplan.services.NoticeService;
import com.edupack.paymentplan.services.PaymentPlanDashboardService;
import com.edupack.paymentplan.services.PaymentPlanSettingsService;
import com.edupack.paymentplan.services.PaymentService;
import com.edupack.paymentplan.services.PlanService;
import com.edupack.paymentplan.services.commands.CreatePlanCommand;
import com.edupack.paymentplan.services.commands.CreateTariffCommand;
import com.edupack.paymentplan.services.commands.EditPeriodCommand;
import com.edupack.paymentplan.services.commands.PayCommand;
import com.edupack.paymentplan.services.commands.ReversePaymentCommand;
import com.edupack.paymentplan.services.commands.UpdateConfigCommand;
import com.edupack.paymentplan.services.commands.UpdateMessageTemplateCommand;
import com.edupack.paymentplan.services.commands.UpdateTariffCommand;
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
@Tag(name = "Payment Plans")
@RequestMapping("/v1/payment-plans")
@RequiredArgsConstructor
public class PaymentPlanController {

    private final PlanService planService;
    private final PaymentService paymentService;
    private final NoticeService noticeService;
    private final PaymentPlanSettingsService settingsService;
    private final PaymentPlanDashboardService dashboardService;

    @GetMapping({"", "/"})
    @Operation(summary = "List payment plans (pageable, optional status and search filters)")
    public ResponseEntity<Page<PaymentPlan>> listPlans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        return ResponseEntity.ok(planService.list(buildPageable(page, size, sort), status, search));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a payment plan by id")
    public ResponseEntity<PaymentPlan> getPlan(@PathVariable Long id) {
        return ResponseEntity.ok(planService.get(id));
    }

    @GetMapping("/{id}/preview")
    @Operation(summary = "Get a plan with its installments, payments and actions")
    public ResponseEntity<PlanService.PlanPreview> previewPlan(@PathVariable Long id) {
        return ResponseEntity.ok(planService.preview(id));
    }

    @PostMapping({"", "/"})
    @Operation(summary = "Create a payment plan and generate its installments")
    public ResponseEntity<PaymentPlan> createPlan(@Valid @RequestBody CreatePlanCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planService.create(command));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a POSTED payment plan")
    public ResponseEntity<PaymentPlan> approvePlan(@PathVariable Long id) {
        return ResponseEntity.ok(planService.approve(id));
    }

    @PostMapping("/{id}/decline")
    @Operation(summary = "Decline a POSTED payment plan")
    public ResponseEntity<PaymentPlan> declinePlan(@PathVariable Long id) {
        return ResponseEntity.ok(planService.decline(id));
    }

    @PostMapping("/{id}/edit-period")
    @Operation(summary = "Change the repayment period and rebuild installments")
    public ResponseEntity<PaymentPlan> editPeriod(
            @PathVariable Long id,
            @Valid @RequestBody EditPeriodCommand command) {
        return ResponseEntity.ok(planService.editPeriod(id, command.newPeriod()));
    }

    @GetMapping("/{id}/payments")
    @Operation(summary = "List payments for a payment plan")
    public ResponseEntity<List<PaymentPlanPayment>> listPayments(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.listPayments(id));
    }

    @PostMapping("/{id}/payments")
    @Operation(summary = "Record a payment and allocate it oldest-first")
    public ResponseEntity<PaymentPlanPayment> pay(
            @PathVariable Long id,
            @Valid @RequestBody PayCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.pay(id, command));
    }

    @PostMapping("/payments/{paymentId}/reverse")
    @Operation(summary = "Reverse a payment and recompute the plan")
    public ResponseEntity<PaymentPlanReversal> reversePayment(
            @PathVariable Long paymentId,
            @RequestBody(required = false) ReversePaymentCommand command,
            @RequestParam(required = false) String approvedBy,
            @RequestParam(required = false) String reason) {
        String resolvedApprovedBy = command != null && command.approvedBy() != null
                ? command.approvedBy() : approvedBy;
        String resolvedReason = command != null && command.reason() != null
                ? command.reason() : reason;
        return ResponseEntity.ok(paymentService.reverse(paymentId, resolvedApprovedBy, resolvedReason));
    }

    @GetMapping("/defaulters")
    @Operation(summary = "List PENDING plans whose end date has passed")
    public ResponseEntity<Page<PaymentPlan>> defaulters(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String[] sort) {
        return ResponseEntity.ok(noticeService.defaulters(buildPageable(page, size, sort)));
    }

    @PostMapping("/defaulters/notices/{level}")
    @Operation(summary = "Issue first notices, second notices or summons")
    public ResponseEntity<List<PaymentPlanNotice>> createNotices(@PathVariable int level) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noticeService.createNotices(level));
    }

    @GetMapping("/tariffs")
    @Operation(summary = "List payment plan tariffs")
    public ResponseEntity<List<PaymentPlanTariff>> listTariffs() {
        return ResponseEntity.ok(settingsService.listTariffs());
    }

    @PostMapping("/tariffs")
    @Operation(summary = "Create a payment plan tariff")
    public ResponseEntity<PaymentPlanTariff> createTariff(
            @Valid @RequestBody CreateTariffCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(settingsService.createTariff(command));
    }

    @PutMapping("/tariffs/{id}")
    @Operation(summary = "Update a payment plan tariff")
    public ResponseEntity<PaymentPlanTariff> updateTariff(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTariffCommand command) {
        return ResponseEntity.ok(settingsService.updateTariff(id, command));
    }

    @DeleteMapping("/tariffs/{id}")
    @Operation(summary = "Delete a payment plan tariff")
    public ResponseEntity<Void> deleteTariff(@PathVariable Long id) {
        settingsService.deleteTariff(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/config")
    @Operation(summary = "Get the payment plan configuration")
    public ResponseEntity<PaymentPlanConfig> getConfig() {
        return ResponseEntity.ok(settingsService.getConfig());
    }

    @PutMapping("/config")
    @Operation(summary = "Update the payment plan configuration")
    public ResponseEntity<PaymentPlanConfig> updateConfig(
            @Valid @RequestBody UpdateConfigCommand command) {
        return ResponseEntity.ok(settingsService.updateConfig(command));
    }

    @GetMapping("/message-template")
    @Operation(summary = "Get the payment plan message template")
    public ResponseEntity<PaymentPlanMessageTemplate> getMessageTemplate() {
        return ResponseEntity.ok(settingsService.getMessageTemplate());
    }

    @PutMapping("/message-template")
    @Operation(summary = "Update the payment plan message template")
    public ResponseEntity<PaymentPlanMessageTemplate> updateMessageTemplate(
            @Valid @RequestBody UpdateMessageTemplateCommand command) {
        return ResponseEntity.ok(settingsService.updateMessageTemplate(command));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Payment plan counts and collection metrics")
    public ResponseEntity<PaymentPlanDashboardService.PaymentPlanDashboard> dashboard() {
        return ResponseEntity.ok(dashboardService.dashboard());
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
