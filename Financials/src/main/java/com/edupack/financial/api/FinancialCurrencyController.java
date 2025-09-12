package com.edupack.financial.api;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeService;
import com.edupack.Leave.context.services.commands.CreateLeaveType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.financial.api
 * @DATE : 08/28/2025
 */
@RestController
@Tag(name = "Financials")
@RequestMapping("/v1/financials")
@AllArgsConstructor
public class FinancialCurrencyController {
    private final HumanResourceLeaveTypeService humanResourceLeaveTypeService;

    @PostMapping("/create-currency")
    @Operation(summary = "Create HumanResourceLeaveType")
    public HumanResourceLeaveType createLeaveType(@RequestBody CreateLeaveType createLeaveType) {
        return humanResourceLeaveTypeService.create(createLeaveType);
    }

    @PutMapping("/update-currency/{currencyId}")
    @Operation(summary = "Update HumanResourceLeaveType")
    public HumanResourceLeaveType updatePayroll(@RequestBody CreateLeaveType updateLeaveTypeContext, @PathVariable Long currencyId) {
        updateLeaveTypeContext.setId(currencyId);
        return humanResourceLeaveTypeService.update(updateLeaveTypeContext);
    }

    @GetMapping("/all-currency")
    @Operation(summary = "Get All Leave Type")
    public Collection<HumanResourceLeaveType> getAllLeaveTypes() {
        return  humanResourceLeaveTypeService.findAllAndDeletedIsFalse();
    }

    @GetMapping("/all-currencys-pageable")
    @Operation(summary = "Get All Leave Types Pageable")
    public Page<HumanResourceLeaveType> getAllPageableTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort // Example: "name,asc" or "price,desc"
    ) {
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]); // field, direction
        if (sort.length > 2) { // Handle multiple sort fields if needed, though usually one is enough for simple cases
            for (int i = 2; i < sort.length; i += 2) {
                sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i+1]), sort[i]));
            }
        }

        Pageable pageable = PageRequest.of(page, size, sorting);
        return  humanResourceLeaveTypeService.findAllAndDeletedIsFalse(pageable, searchQuery);
    }

    @Operation(summary = "Activate/Deactivate Human Resource Leave Type")
    @GetMapping("/activate-currency/{currencyId}/{status}")
    public HumanResourceLeaveType activateLeaveType(
            @PathVariable("currencyId") Long currencyId,
            @PathVariable("status") boolean status) {
        return humanResourceLeaveTypeService.activateOrDeactivate(currencyId, status);
    }

    @GetMapping("/get-currency-by-id/{currencyId}")
    @Operation(summary = "Get currency by id")
    public HumanResourceLeaveType getLeaveType(@PathVariable Long currencyId) {
        return humanResourceLeaveTypeService.findById(currencyId);
    }

    @DeleteMapping("/delete-currency/{currencyId}")
    @Operation(summary = "Permanently Delete currency")
    public void delete(@PathVariable long currencyId) {
        humanResourceLeaveTypeService.delete(currencyId);
    }

    @DeleteMapping("/soft-delete-currency/{currencyId}")
    @Operation(summary = "Delete currency by id")
    public void softDelete(@PathVariable Long currencyId){
        humanResourceLeaveTypeService.pseudoDelete(currencyId);
    }
}
