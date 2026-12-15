package com.edupack.financialcore.api;

import com.edupack.financialcore.Model.FinanceBudget;
import com.edupack.financialcore.Model.FinanceBudgetAllocation;
import com.edupack.financialcore.Repositories.FinanceBudgetAllocationRepository;
import com.edupack.financialcore.Repositories.FinanceBudgetRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@Tag(name = "Finance Budgets")
@RequestMapping("/v1/finance/budgets")
public class FinanceBudgetController {

    private static final Set<String> ALLOCATION_UNIT_TYPES = Set.of("SUB_DEPARTMENT", "SECTION");

    private final FinanceBudgetRepository repository;
    private final FinanceBudgetAllocationRepository allocationRepository;

    public FinanceBudgetController(FinanceBudgetRepository repository,
                                   FinanceBudgetAllocationRepository allocationRepository) {
        this.repository = repository;
        this.allocationRepository = allocationRepository;
    }

    public record AllocationLine(Long unitId, String unitType, String unitName, String unitCode,
                                 Long parentUnitId, String parentUnitName,
                                 BigDecimal amount, BigDecimal allocationPercent, String notes) {
    }

    public record AllocationRequest(List<AllocationLine> allocations) {
    }

    @GetMapping
    @Operation(summary = "List cost-centre budget lines")
    public List<FinanceBudget> list(@RequestParam(required = false) String budgetType,
                                    @RequestParam(required = false) Long fiscalYearId) {
        if (budgetType != null && !budgetType.isBlank()) {
            return repository.findByDeletedFalseAndBudgetTypeOrderByCreatedDateDesc(budgetType.toUpperCase());
        }
        if (fiscalYearId != null) {
            return repository.findByDeletedFalseAndFiscalYearIdOrderByCreatedDateDesc(fiscalYearId);
        }
        return repository.findByDeletedFalseOrderByCreatedDateDesc();
    }

    @PostMapping
    @Operation(summary = "Create a budget line")
    public FinanceBudget create(@RequestBody FinanceBudget input) {
        input.setId(null);
        input.setActive(true);
        input.setDeleted(false);
        if (input.getConsumedAmount() == null) input.setConsumedAmount(BigDecimal.ZERO);
        if (input.getBudgetAmount() == null) input.setBudgetAmount(BigDecimal.ZERO);
        if (input.getStatus() == null || input.getStatus().isBlank()) input.setStatus("ACTIVE");
        if (input.getBudgetType() == null || input.getBudgetType().isBlank()) input.setBudgetType("GENERAL");
        return repository.save(input);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a budget line")
    public FinanceBudget update(@PathVariable Long id, @RequestBody FinanceBudget input) {
        input.setId(id);
        return repository.save(input);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a budget line")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }

    @GetMapping("/{id}/allocations")
    @Operation(summary = "List department budget allocations")
    public List<FinanceBudgetAllocation> allocations(@PathVariable Long id) {
        requireBudget(id);
        return allocationRepository.findByBudgetIdAndDeletedFalseOrderByUnitTypeAscUnitNameAsc(id);
    }

    @PutMapping("/{id}/allocations")
    @Transactional
    @Operation(summary = "Replace department budget allocations")
    public List<FinanceBudgetAllocation> replaceAllocations(@PathVariable Long id,
                                                             @RequestBody AllocationRequest request) {
        FinanceBudget budget = requireBudget(id);
        List<AllocationLine> lines = request == null || request.allocations() == null
                ? List.of() : request.allocations();

        BigDecimal total = lines.stream()
                .map(line -> line.amount() == null ? BigDecimal.ZERO : line.amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.compareTo(budget.getBudgetAmount()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Allocated amount " + total.toPlainString()
                            + " exceeds budget " + budget.getBudgetAmount().toPlainString());
        }

        allocationRepository.deleteByBudgetId(id);
        List<FinanceBudgetAllocation> saved = lines.stream().map(line -> {
            String unitType = line.unitType() == null ? "" : line.unitType().trim().toUpperCase();
            if (!ALLOCATION_UNIT_TYPES.contains(unitType)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Unsupported allocation unit type: " + line.unitType());
            }
            BigDecimal amount = line.amount() == null ? BigDecimal.ZERO : line.amount();
            if (amount.signum() < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Allocation amount cannot be negative");
            }
            FinanceBudgetAllocation allocation = new FinanceBudgetAllocation();
            allocation.setBudgetId(id);
            allocation.setUnitType(unitType);
            allocation.setUnitId(line.unitId());
            allocation.setUnitName(line.unitName());
            allocation.setUnitCode(line.unitCode());
            allocation.setParentUnitId(line.parentUnitId());
            allocation.setParentUnitName(line.parentUnitName());
            allocation.setAmount(amount);
            allocation.setAllocationPercent(line.allocationPercent());
            allocation.setNotes(line.notes());
            return allocationRepository.save(allocation);
        }).toList();
        return saved;
    }

    private FinanceBudget requireBudget(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Budget not found"));
    }

    @GetMapping("/overview")
    @Operation(summary = "Budget line totals by scope")
    public Map<String, Object> overview() {
        Map<String, Object> totals = new LinkedHashMap<>();
        for (String type : List.of("PROCUREMENT", "VOUCHER", "GENERAL")) {
            List<FinanceBudget> lines = repository
                    .findByDeletedFalseAndBudgetTypeOrderByCreatedDateDesc(type);
            BigDecimal budget = lines.stream()
                    .map(FinanceBudget::getBudgetAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal consumed = lines.stream()
                    .map(FinanceBudget::getConsumedAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("lines", lines.size());
            summary.put("budget", budget);
            summary.put("consumed", consumed);
            summary.put("remaining", budget.subtract(consumed));
            totals.put(type.toLowerCase(), summary);
        }
        return totals;
    }
}
