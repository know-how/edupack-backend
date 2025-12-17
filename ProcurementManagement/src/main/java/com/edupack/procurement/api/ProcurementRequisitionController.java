package com.edupack.procurement.api;

import com.edupack.procurement.requisition.Models.ProcurementRequisition;
import com.edupack.procurement.requisition.service.ProcurementRequisitionService;
import com.edupack.procurement.requisition.service.commads.CreateRequisition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Procurement Requisition Management
 * Handles requisition creation, approval workflow, and tracking
 */
@RestController
@RequestMapping("/api/v1/procurement/requisitions")
@RequiredArgsConstructor
@Tag(name = "Procurement Requisitions", description = "Procurement requisition management endpoints")
public class ProcurementRequisitionController {

    private final ProcurementRequisitionService requisitionService;

    @PostMapping
    @Operation(summary = "Create requisition", description = "Creates a new procurement requisition")
    public ResponseEntity<ProcurementRequisition> createRequisition(
            @Valid @RequestBody CreateRequisition createRequisition) {
        ProcurementRequisition requisition = requisitionService.create(createRequisition);
        return ResponseEntity.status(HttpStatus.CREATED).body(requisition);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update requisition", description = "Updates an existing requisition")
    public ResponseEntity<ProcurementRequisition> updateRequisition(
            @PathVariable Long id,
            @Valid @RequestBody CreateRequisition updateRequisition) {
        ProcurementRequisition requisition = requisitionService.update(updateRequisition);
        return ResponseEntity.ok(requisition);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get requisition by ID", description = "Retrieves a requisition by its ID")
    public ResponseEntity<ProcurementRequisition> getRequisitionById(@PathVariable Long id) {
        ProcurementRequisition requisition = requisitionService.findById(id);
        return ResponseEntity.ok(requisition);
    }

    @GetMapping
    @Operation(summary = "Get all requisitions", description = "Retrieves all requisitions with pagination")
    public ResponseEntity<Page<ProcurementRequisition>> getAllRequisitions(Pageable pageable) {
        Page<ProcurementRequisition> requisitions = requisitionService.findAll(pageable);
        return ResponseEntity.ok(requisitions);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete requisition", description = "Deletes a requisition by ID")
    public ResponseEntity<Void> deleteRequisition(@PathVariable Long id) {
        requisitionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve requisition", description = "Approves a requisition and moves it to next stage")
    public ResponseEntity<ProcurementRequisition> approveRequisition(@PathVariable Long id) {
        ProcurementRequisition requisition = requisitionService.approve(id);
        return ResponseEntity.ok(requisition);
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject requisition", description = "Rejects a requisition")
    public ResponseEntity<ProcurementRequisition> rejectRequisition(
            @PathVariable Long id,
            @RequestParam String reason) {
        ProcurementRequisition requisition = requisitionService.reject(id, reason);
        return ResponseEntity.ok(requisition);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get requisitions by status", description = "Retrieves requisitions filtered by status")
    public ResponseEntity<Page<ProcurementRequisition>> getRequisitionsByStatus(
            @PathVariable String status,
            Pageable pageable) {
        Page<ProcurementRequisition> requisitions = requisitionService.findByStatus(status, pageable);
        return ResponseEntity.ok(requisitions);
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Get requisitions by department", description = "Retrieves requisitions for a specific department")
    public ResponseEntity<Page<ProcurementRequisition>> getRequisitionsByDepartment(
            @PathVariable Long departmentId,
            Pageable pageable) {
        Page<ProcurementRequisition> requisitions = requisitionService.findByDepartment(departmentId, pageable);
        return ResponseEntity.ok(requisitions);
    }
}
