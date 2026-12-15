package com.edupack.procurement.api;

import com.edupack.procurement.Model.ProcurementOrderAttachment;
import com.edupack.procurement.Model.ProcurementOrderCondition;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import com.edupack.procurement.Model.ProcurementOrderHistory;
import com.edupack.procurement.services.OrderService;
import com.edupack.procurement.services.commands.CreateOrderAttachmentCommand;
import com.edupack.procurement.services.commands.CreateOrderConditionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Procurement")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementOrderController {

    private final OrderService orderService;

    @GetMapping("/orders")
    @Operation(summary = "List purchase orders (pageable)")
    public Page<ProcurementOrderHeader> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return orderService.findAll(PageableSupport.build(page, size, sort));
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "Get a purchase order")
    public ProcurementOrderHeader findById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @PostMapping("/orders/{id}/submit-to-voucher")
    @Operation(summary = "Submit a purchase order to the voucher workflow")
    public ProcurementOrderHeader submitToVoucher(@PathVariable Long id) {
        return orderService.submitToVoucher(id);
    }

    @PostMapping("/orders/{id}/cancel")
    @Operation(summary = "Cancel a purchase order")
    public ProcurementOrderHeader cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }

    @PostMapping("/orders/{id}/conditions")
    @Operation(summary = "Add a purchase order condition")
    public ResponseEntity<ProcurementOrderCondition> addCondition(
            @PathVariable Long id,
            @RequestBody CreateOrderConditionCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.addCondition(id, command));
    }

    @GetMapping("/orders/{id}/conditions")
    @Operation(summary = "List purchase order conditions")
    public List<ProcurementOrderCondition> findConditions(@PathVariable Long id) {
        return orderService.findConditions(id);
    }

    @PostMapping("/orders/{id}/attachments")
    @Operation(summary = "Add a purchase order attachment")
    public ResponseEntity<ProcurementOrderAttachment> addAttachment(
            @PathVariable Long id,
            @RequestBody CreateOrderAttachmentCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.addAttachment(id, command));
    }

    @GetMapping("/orders/{id}/history")
    @Operation(summary = "List purchase order history")
    public List<ProcurementOrderHistory> findHistory(@PathVariable Long id) {
        return orderService.findHistory(id);
    }
}
