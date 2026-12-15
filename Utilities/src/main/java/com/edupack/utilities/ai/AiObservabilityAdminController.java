package com.edupack.utilities.ai;

import com.edupack.utilities.ai.audit.AiInteractionAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin observability: AI health, interaction audit and aggregate stats. */
@RestController
@RequestMapping("/api/admin/ai")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
public class AiObservabilityAdminController {

    private final AiObservabilityService observabilityService;
    private final AiInteractionAuditService auditService;

    @GetMapping("/observability")
    public AiObservabilityService.HealthView observability() {
        return observabilityService.health();
    }

    @GetMapping("/interactions")
    public List<AiInteractionAuditService.InteractionEntry> interactions(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) Boolean success,
            @RequestParam(defaultValue = "50") int limit) {
        return auditService.list(type, actor, success, limit);
    }

    @GetMapping("/interactions/stats")
    public AiInteractionAuditService.InteractionStats stats(
            @RequestParam(defaultValue = "7") int days) {
        return auditService.stats(days);
    }
}
