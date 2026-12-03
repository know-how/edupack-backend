package com.edupack.Leave.context.controllers;

import com.edupack.Leave.context.Models.HumanResourceLeaveBalance;
import com.edupack.Leave.context.services.HumanResourceLeaveBalanceService;
import com.edupack.Leave.context.services.commands.CreateLeaveBalance;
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
public class HumanResourceLeaveBalanceController {

    private final HumanResourceLeaveBalanceService humanResourceLeaveBalanceService;

    public HumanResourceLeaveBalanceController(HumanResourceLeaveBalanceService humanResourceLeaveBalanceService) {
        this.humanResourceLeaveBalanceService = humanResourceLeaveBalanceService;
    }

    @PostMapping("/balance")
    @Operation(summary = "Create leave balance")
    public HumanResourceLeaveBalance create(@RequestBody CreateLeaveBalance createLeaveBalance) {
        return humanResourceLeaveBalanceService.create(createLeaveBalance);
    }

    @PutMapping("/balance")
    @Operation(summary = "Update leave balance")
    public HumanResourceLeaveBalance update(@RequestBody CreateLeaveBalance createLeaveBalance) {
        return humanResourceLeaveBalanceService.update(createLeaveBalance);
    }

    @GetMapping("/balance/all")
    @Operation(summary = "Get all leave balances")
    public Collection<HumanResourceLeaveBalance> getAll() {
        return humanResourceLeaveBalanceService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/balance")
    @Operation(summary = "Get all leave balances with pagination")
    public Page<HumanResourceLeaveBalance> getAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        PageRequest pageRequest = PageRequest.of(page, size, sorting);
        return humanResourceLeaveBalanceService.findAllAndDeletedIsFalse(pageRequest, searchQuery);
    }

    @GetMapping("/balance/{id}")
    @Operation(summary = "Get leave balance by ID")
    public HumanResourceLeaveBalance getById(@PathVariable long id) {
        return humanResourceLeaveBalanceService.findById(id);
    }

    @PutMapping("/balance/{id}/status")
    @Operation(summary = "Activate or deactivate leave balance")
    public HumanResourceLeaveBalance activateOrDeactivate(@PathVariable long id, @RequestParam boolean status) {
        return humanResourceLeaveBalanceService.activateOrDeactivate(id, status);
    }

    @DeleteMapping("/balance/{id}/soft")
    @Operation(summary = "Soft delete leave balance")
    public void softDelete(@PathVariable long id) {
        humanResourceLeaveBalanceService.pseudoDelete(id);
    }

    @DeleteMapping("/balance/{id}")
    @Operation(summary = "Hard delete leave balance")
    public void hardDelete(@PathVariable long id) {
        humanResourceLeaveBalanceService.delete(id);
    }
}
