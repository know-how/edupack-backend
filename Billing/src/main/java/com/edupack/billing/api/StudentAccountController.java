package com.edupack.billing.api;

import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.services.StudentAccountService;
import com.edupack.billing.services.commands.CreateStudentAccountCommand;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Billing — Student Accounts")
@RequestMapping("/api/billing/accounts")
@AllArgsConstructor
public class StudentAccountController {

    private final StudentAccountService service;

    @GetMapping({"/all", "/", ""})
    @Operation(summary = "List all student accounts")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(service.findAll(Pageable.unpaged()).getContent());
    }

    @GetMapping("/pageable")
    @Operation(summary = "Page through student accounts")
    public Page<StudentAccount> pageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        return service.findAll(PageRequest.of(page, size, toSort(sort)));
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get the account of a student")
    public StudentAccount byStudent(@PathVariable Long studentId) {
        return service.findByStudentId(studentId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student account by id")
    public StudentAccount findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping({"/", ""})
    @Operation(summary = "Open a student account")
    public StudentAccount create(@RequestBody CreateStudentAccountCommand command) {
        return service.create(command);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a student account")
    public StudentAccount update(@PathVariable Long id, @RequestBody CreateStudentAccountCommand command) {
        return service.update(id, command);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a student account")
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
