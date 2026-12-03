package com.edupack.Leave.context.controllers;

import com.edupack.Leave.context.Models.HumanResourceLeaveLedger;
import com.edupack.Leave.context.services.HumanResourceLeaveLedgerService;
import com.edupack.Leave.context.services.commands.CreateLeaveLedger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.controllers
 * @Date 20/09/2023
 */
@RestController
@Tag(name = "Human Resource Leave")
@RequestMapping("/v1/hr/leave")
public class HumanResourceLeaveLedgerController {

    private final HumanResourceLeaveLedgerService humanResourceLeaveLedgerService;

    public HumanResourceLeaveLedgerController(HumanResourceLeaveLedgerService humanResourceLeaveLedgerService) {
        this.humanResourceLeaveLedgerService = humanResourceLeaveLedgerService;
    }

    @PostMapping("/ledger")
    @Operation(summary = "Create leave ledger entry")
    public HumanResourceLeaveLedger create(@RequestBody CreateLeaveLedger createLeaveLedger) {
        return humanResourceLeaveLedgerService.create(createLeaveLedger);
    }

    @PutMapping("/ledger")
    @Operation(summary = "Update leave ledger entry")
    public HumanResourceLeaveLedger update(@RequestBody CreateLeaveLedger createLeaveLedger) {
        return humanResourceLeaveLedgerService.update(createLeaveLedger);
    }

    @GetMapping("/ledger/all")
    @Operation(summary = "Get all leave ledger entries")
    public Collection<HumanResourceLeaveLedger> getAll() {
        return humanResourceLeaveLedgerService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/ledger")
    @Operation(summary = "Get all leave ledger entries with pagination")
    public Page<HumanResourceLeaveLedger> getAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        PageRequest pageRequest = PageRequest.of(page, size, sorting);
        return humanResourceLeaveLedgerService.findAllAndDeletedIsFalse(pageRequest, searchQuery);
    }

    @GetMapping("/ledger/{id}")
    @Operation(summary = "Get leave ledger entry by ID")
    public HumanResourceLeaveLedger getById(@PathVariable long id) {
        return humanResourceLeaveLedgerService.findById(id);
    }

    @PutMapping("/ledger/{id}/status")
    @Operation(summary = "Activate or deactivate leave ledger entry")
    public HumanResourceLeaveLedger activateOrDeactivate(@PathVariable long id, @RequestParam boolean status) {
        return humanResourceLeaveLedgerService.activateOrDeactivate(id, status);
    }

    @DeleteMapping("/ledger/{id}/soft")
    @Operation(summary = "Soft delete leave ledger entry")
    public void softDelete(@PathVariable long id) {
        humanResourceLeaveLedgerService.pseudoDelete(id);
    }

    @DeleteMapping("/ledger/{id}")
    @Operation(summary = "Hard delete leave ledger entry")
    public void hardDelete(@PathVariable long id) {
        humanResourceLeaveLedgerService.delete(id);
    }
}
