package com.edupack.procurement.api;

import com.edupack.procurement.Model.ProcurementOrderVariation;
import com.edupack.procurement.services.VariationService;
import com.edupack.procurement.services.commands.CreateVariationCommand;
import com.edupack.procurement.services.commands.DecisionCommand;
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

@RestController
@Tag(name = "Procurement")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementVariationController {

    private final VariationService variationService;

    @PostMapping("/orders/{orderId}/variations")
    @Operation(summary = "Create a purchase order variation")
    public ResponseEntity<ProcurementOrderVariation> create(
            @PathVariable Long orderId,
            @RequestBody CreateVariationCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(variationService.create(orderId, command));
    }

    @PostMapping("/variations/{id}/approve")
    @Operation(summary = "Approve a purchase order variation")
    public ProcurementOrderVariation approve(
            @PathVariable Long id,
            @RequestBody(required = false) DecisionCommand command) {
        return variationService.approve(id, command);
    }

    @PostMapping("/variations/{id}/reject")
    @Operation(summary = "Reject a purchase order variation")
    public ProcurementOrderVariation reject(
            @PathVariable Long id,
            @RequestBody(required = false) DecisionCommand command) {
        return variationService.reject(id, command);
    }

    @GetMapping("/variations")
    @Operation(summary = "List purchase order variations (pageable)")
    public Page<ProcurementOrderVariation> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return variationService.findAll(PageableSupport.build(page, size, sort));
    }
}
