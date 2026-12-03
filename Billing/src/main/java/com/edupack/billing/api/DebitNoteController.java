package com.edupack.billing.api;

import com.edupack.billing.Model.DebitNote;
import com.edupack.billing.services.DebitNoteService;
import com.edupack.billing.services.commands.CreateDebitNoteCommand;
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

import java.util.Map;

@RestController
@Tag(name = "Billing — Debit Notes")
@RequestMapping("/api/billing/debit-notes")
@AllArgsConstructor
public class DebitNoteController {

    private final DebitNoteService service;

    @GetMapping({"/all", "/", ""})
    @Operation(summary = "List all debit notes")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(service.findAll(Pageable.unpaged()).getContent());
    }

    @GetMapping("/pageable")
    @Operation(summary = "Page through debit notes")
    public Page<DebitNote> pageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return service.findAll(PageRequest.of(page, size, toSort(sort)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a debit note by id")
    public DebitNote findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping({"/", ""})
    @Operation(summary = "Create a DRAFT debit note")
    public DebitNote create(@RequestBody CreateDebitNoteCommand command) {
        return service.create(command);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a debit note")
    public DebitNote approve(@PathVariable Long id, @RequestBody(required = false) Map<String, Long> body) {
        Long approvedBy = body == null ? null : body.get("approvedBy");
        return service.approve(id, approvedBy);
    }

    @PostMapping("/{id}/post")
    @Operation(summary = "Post a debit note — posts its journal (DR AR, CR revenue)")
    public DebitNote post(@PathVariable Long id) {
        return service.post(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a debit note")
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
