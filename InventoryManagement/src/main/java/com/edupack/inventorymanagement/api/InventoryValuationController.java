package com.edupack.inventorymanagement.api;

import com.edupack.inventorymanagement.Models.InventoryValuation;
import com.edupack.inventorymanagement.services.InventoryValuationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller for Inventory Valuation
 * Provides read access to valuations and a recalculation trigger
 */
@RestController
@RequestMapping("/api/v1/inventory/valuations")
@RequiredArgsConstructor
@Tag(name = "Inventory Valuations", description = "Inventory valuation endpoints")
public class InventoryValuationController {

    private final InventoryValuationService valuationService;

    @GetMapping
    @Operation(summary = "Get all valuations", description = "Retrieves inventory valuations with pagination")
    public ResponseEntity<Page<InventoryValuation>> getAllValuations(Pageable pageable) {
        Page<InventoryValuation> valuations = valuationService.findAll(pageable, null);
        return ResponseEntity.ok(valuations);
    }

    @PostMapping("/recalculate")
    @Operation(summary = "Recalculate valuations", description = "Recalculates inventory valuation rows from stock transactions")
    public ResponseEntity<List<InventoryValuation>> recalculateValuations() {
        return ResponseEntity.ok(valuationService.recalculate());
    }
}
