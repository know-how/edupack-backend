package com.edupack.utilities.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Authenticated AI health summary. */
@RestController
@RequestMapping("/api/ai/health")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AiHealthController {

    private final AiObservabilityService observabilityService;

    @GetMapping
    public AiObservabilityService.HealthView health() {
        return observabilityService.health();
    }
}
