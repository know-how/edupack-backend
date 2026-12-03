package com.edupack.Leave.context.controllers;

import com.edupack.Leave.context.Models.HumanResourceLeaveAccrual;
import com.edupack.Leave.context.services.HumanResourceLeaveAccrualService;
import com.edupack.Leave.context.services.commands.CreateLeaveAccrual;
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
public class HumanResourceLeaveAccrualController {

    private final HumanResourceLeaveAccrualService humanResourceLeaveAccrualService;

    public HumanResourceLeaveAccrualController(HumanResourceLeaveAccrualService humanResourceLeaveAccrualService) {
        this.humanResourceLeaveAccrualService = humanResourceLeaveAccrualService;
    }

    @PostMapping("/accrual")
    @Operation(summary = "Create leave accrual")
    public HumanResourceLeaveAccrual create(@RequestBody CreateLeaveAccrual createLeaveAccrual) {
        return humanResourceLeaveAccrualService.create(createLeaveAccrual);
    }

    @PutMapping("/accrual")
    @Operation(summary = "Update leave accrual")
    public HumanResourceLeaveAccrual update(@RequestBody CreateLeaveAccrual createLeaveAccrual) {
        return humanResourceLeaveAccrualService.update(createLeaveAccrual);
    }

    @GetMapping("/accrual/all")
    @Operation(summary = "Get all leave accruals")
    public Collection<HumanResourceLeaveAccrual> getAll() {
        return humanResourceLeaveAccrualService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/accrual")
    @Operation(summary = "Get all leave accruals with pagination")
    public Page<HumanResourceLeaveAccrual> getAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        PageRequest pageRequest = PageRequest.of(page, size, sorting);
        return humanResourceLeaveAccrualService.findAllAndDeletedIsFalse(pageRequest, searchQuery);
    }

    @GetMapping("/accrual/{id}")
    @Operation(summary = "Get leave accrual by ID")
    public HumanResourceLeaveAccrual getById(@PathVariable long id) {
        return humanResourceLeaveAccrualService.findById(id);
    }

    @PutMapping("/accrual/{id}/status")
    @Operation(summary = "Activate or deactivate leave accrual")
    public HumanResourceLeaveAccrual activateOrDeactivate(@PathVariable long id, @RequestParam boolean status) {
        return humanResourceLeaveAccrualService.activateOrDeactivate(id, status);
    }

    @DeleteMapping("/accrual/{id}/soft")
    @Operation(summary = "Soft delete leave accrual")
    public void softDelete(@PathVariable long id) {
        humanResourceLeaveAccrualService.pseudoDelete(id);
    }

    @DeleteMapping("/accrual/{id}")
    @Operation(summary = "Hard delete leave accrual")
    public void hardDelete(@PathVariable long id) {
        humanResourceLeaveAccrualService.delete(id);
    }
}
