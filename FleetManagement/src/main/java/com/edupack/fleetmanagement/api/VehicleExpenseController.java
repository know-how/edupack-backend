package com.edupack.fleetmanagement.api;

import com.edupack.fleetmanagement.Model.VehicleExpense;
import com.edupack.fleetmanagement.services.VehicleExpenseService;
import com.edupack.fleetmanagement.services.commands.CreateVehicleExpenseCommand;
import com.edupack.fleetmanagement.services.dto.VehicleExpenseSummary;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Fleet — Expenses")
@RequestMapping("/api/fleet/expenses")
@RequiredArgsConstructor
public class VehicleExpenseController {

    private final VehicleExpenseService expenseService;

    @GetMapping({"/all", "/", ""})
    public ResponseEntity<List<VehicleExpense>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.findAll());
    }

    @GetMapping("/pageable")
    public Page<VehicleExpense> getPageableExpenses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchQuery,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        Pageable pageable = PageRequest.of(page, size, toSort(sort));
        return expenseService.findAll(pageable, searchQuery);
    }

    @GetMapping("/summary")
    public ResponseEntity<VehicleExpenseSummary> getSummary() {
        return ResponseEntity.ok(expenseService.getSummary());
    }

    @GetMapping("/by-vehicle/{vehicleId}")
    public ResponseEntity<List<VehicleExpense>> getExpensesByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(expenseService.findByVehicle(vehicleId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleExpense> getExpense(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.findById(id));
    }

    @PostMapping({"/", ""})
    public ResponseEntity<VehicleExpense> createExpense(
            @Valid @RequestBody CreateVehicleExpenseCommand command) {
        return ResponseEntity.ok(expenseService.create(command));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleExpense> updateExpense(
            @PathVariable Long id, @Valid @RequestBody CreateVehicleExpenseCommand command) {
        return ResponseEntity.ok(expenseService.update(id, command));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Sort toSort(String[] sort) {
        if (sort == null || sort.length == 0) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        if (sort.length == 1) {
            String[] parts = sort[0].split(",");
            return Sort.by(Sort.Direction.fromString(parts.length > 1 ? parts[1] : "asc"), parts[0]);
        }
        Sort sorting = Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        for (int i = 2; i + 1 < sort.length; i += 2) {
            sorting = sorting.and(Sort.by(Sort.Direction.fromString(sort[i + 1]), sort[i]));
        }
        return sorting;
    }
}
