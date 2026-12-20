package com.edupack.feesmanagement.api;

import com.edupack.feesmanagement.Models.FeeWaiver;
import com.edupack.feesmanagement.services.FeeWaiverService;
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
public class FeeWaiverController {
    private final FeeWaiverService service;

    @GetMapping("/fee-waivers")
    @Operation(summary = "List fee waivers")
    public List<FeeWaiver> list(@RequestParam(required = false) Long studentId) {
        return studentId == null ? service.findAll() : service.findByStudent(studentId);
    }

    @PostMapping("/fee-waivers/create")
    @Operation(summary = "Create a fee waiver request")
    public FeeWaiver create(@RequestBody FeeFeatureCommands.CreateFeeWaiver command) {
        return service.create(command);
    }

    @PostMapping("/fee-waivers/{id}/approve")
    public FeeWaiver approve(@PathVariable Long id, Principal principal) {
        return service.setStatus(id, "APPROVED", principal == null ? "system" : principal.getName());
    }

    @PostMapping("/fee-waivers/{id}/reject")
    public FeeWaiver reject(@PathVariable Long id, Principal principal) {
        return service.setStatus(id, "REJECTED", principal == null ? "system" : principal.getName());
    }

    @DeleteMapping("/fee-waivers/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        service.delete(id);
        return Map.of("message", "Fee waiver removed");
    }
}
