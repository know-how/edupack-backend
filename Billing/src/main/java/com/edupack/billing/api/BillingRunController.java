package com.edupack.billing.api;

import com.edupack.billing.Model.BillingRun;
import com.edupack.billing.services.BillingRunService;
import com.edupack.billing.services.commands.CreateBillingRunCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Billing — Runs")
@RequestMapping("/api/billing/runs")
@AllArgsConstructor
public class BillingRunController {

    private final BillingRunService service;

    @GetMapping({"/all", "/", ""})
    @Operation(summary = "List all billing runs")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(service.findAll(Pageable.unpaged()).getContent());
    }

    @GetMapping("/pageable")
    @Operation(summary = "Page through billing runs")
    public Page<BillingRun> pageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return service.findAll(PageRequest.of(page, size, toSort(sort)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a billing run by id")
    public BillingRun findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping({"/", ""})
    @Operation(summary = "Create a DRAFT billing run")
    public BillingRun create(@RequestBody CreateBillingRunCommand command) {
        return service.create(command);
    }

    @PostMapping("/{id}/execute")
    @Operation(summary = "Execute a billing run — generates + issues one invoice per active student account")
    public BillingRun execute(@PathVariable Long id) {
        return service.execute(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a billing run")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    private Sort toSort(String[] sort) {
        if (sort == null || sort.length == 0) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        Sort.Direction direction = sort.length > 1 && "desc".equalsIgnoreCase(sort[1])
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, sort[0]);
    }
}
