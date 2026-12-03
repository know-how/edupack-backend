package com.edupack.Leave.context.controllers;

import com.edupack.Leave.context.Models.HumanResourceLeaveCarryOver;
import com.edupack.Leave.context.services.HumanResourceLeaveCarryOverService;
import com.edupack.Leave.context.services.commands.CreateLeaveCarryOver;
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
public class HumanResourceLeaveCarryOverController {

    private final HumanResourceLeaveCarryOverService humanResourceLeaveCarryOverService;

    public HumanResourceLeaveCarryOverController(HumanResourceLeaveCarryOverService humanResourceLeaveCarryOverService) {
        this.humanResourceLeaveCarryOverService = humanResourceLeaveCarryOverService;
    }

    @PostMapping("/carry-over")
    @Operation(summary = "Create leave carry over")
    public HumanResourceLeaveCarryOver create(@RequestBody CreateLeaveCarryOver createLeaveCarryOver) {
        return humanResourceLeaveCarryOverService.create(createLeaveCarryOver);
    }

    @PutMapping("/carry-over")
    @Operation(summary = "Update leave carry over")
    public HumanResourceLeaveCarryOver update(@RequestBody CreateLeaveCarryOver createLeaveCarryOver) {
        return humanResourceLeaveCarryOverService.update(createLeaveCarryOver);
    }

    @GetMapping("/carry-over/all")
    @Operation(summary = "Get all leave carry overs")
    public Collection<HumanResourceLeaveCarryOver> getAll() {
        return humanResourceLeaveCarryOverService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/carry-over")
    @Operation(summary = "Get all leave carry overs with pagination")
    public Page<HumanResourceLeaveCarryOver> getAllPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        PageRequest pageRequest = PageRequest.of(page, size, sorting);
        return humanResourceLeaveCarryOverService.findAllAndDeletedIsFalse(pageRequest, searchQuery);
    }

    @GetMapping("/carry-over/{id}")
    @Operation(summary = "Get leave carry over by ID")
    public HumanResourceLeaveCarryOver getById(@PathVariable long id) {
        return humanResourceLeaveCarryOverService.findById(id);
    }

    @PutMapping("/carry-over/{id}/status")
    @Operation(summary = "Activate or deactivate leave carry over")
    public HumanResourceLeaveCarryOver activateOrDeactivate(@PathVariable long id, @RequestParam boolean status) {
        return humanResourceLeaveCarryOverService.activateOrDeactivate(id, status);
    }

    @DeleteMapping("/carry-over/{id}/soft")
    @Operation(summary = "Soft delete leave carry over")
    public void softDelete(@PathVariable long id) {
        humanResourceLeaveCarryOverService.pseudoDelete(id);
    }

    @DeleteMapping("/carry-over/{id}")
    @Operation(summary = "Hard delete leave carry over")
    public void hardDelete(@PathVariable long id) {
        humanResourceLeaveCarryOverService.delete(id);
    }
}
