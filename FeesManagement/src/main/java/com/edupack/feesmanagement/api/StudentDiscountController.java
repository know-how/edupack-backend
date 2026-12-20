package com.edupack.feesmanagement.api;

import com.edupack.feesmanagement.Models.StudentDiscount;
import com.edupack.feesmanagement.services.StudentDiscountService;
import com.edupack.feesmanagement.services.commands.FeeFeatureCommands;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Fees Management")
@RequestMapping("/v1/fees-management")
@RequiredArgsConstructor
public class StudentDiscountController {
    private final StudentDiscountService service;

    @GetMapping("/student-discounts")
    @Operation(summary = "List student discount assignments")
    public List<StudentDiscount> list(@RequestParam(required = false) Long studentId) {
        return studentId == null ? service.findAll() : service.findByStudent(studentId);
    }

    @PostMapping("/student-discounts/create")
    @Operation(summary = "Assign a discount to a student")
    public StudentDiscount create(@RequestBody FeeFeatureCommands.CreateStudentDiscount command) {
        return service.create(command);
    }

    @PostMapping("/student-discounts/{id}/approve")
    public StudentDiscount approve(@PathVariable Long id, Principal principal) {
        return service.setStatus(id, "APPROVED", principal == null ? "system" : principal.getName());
    }

    @PostMapping("/student-discounts/{id}/reject")
    public StudentDiscount reject(@PathVariable Long id, Principal principal) {
        return service.setStatus(id, "REJECTED", principal == null ? "system" : principal.getName());
    }

    @DeleteMapping("/student-discounts/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        service.delete(id);
        return Map.of("message", "Student discount removed");
    }
}
