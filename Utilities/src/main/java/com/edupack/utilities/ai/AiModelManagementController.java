package com.edupack.utilities.ai;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin API for AI model management: task routing, model lifecycle and
 * provider health.
 */
@RestController
@RequestMapping("/api/admin/ai")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
public class AiModelManagementController {

    private final AiModelManagementService managementService;
    private final AiModelHealthService healthService;

    @GetMapping("/routing")
    public AiModelManagementService.RoutingView routing() {
        return managementService.routingView();
    }

    @PutMapping("/routing/{taskType}")
    public AiModelManagementService.TaskMapping setTaskMapping(
            @PathVariable String taskType,
            @Valid @RequestBody AiTaskMappingRequest request) {
        return managementService.setTaskMapping(taskType, request.providerId(), request.modelId());
    }

    @DeleteMapping("/routing/{taskType}")
    public void removeTaskMapping(@PathVariable String taskType) {
        managementService.removeTaskMapping(taskType);
    }

    @GetMapping("/models")
    public List<AiModelManagementService.ModelOption> models() {
        return managementService.listModels();
    }

    @PutMapping("/models/{providerId}/{modelId}/settings")
    public AiModelManagementService.ModelOption updateModelSettings(
            @PathVariable String providerId,
            @PathVariable String modelId,
            @Valid @RequestBody AiModelSettingsRequest request) {
        return managementService.updateModelSettings(providerId, modelId, request);
    }

    @GetMapping("/health")
    public List<AiModelManagementService.HealthSummary> health() {
        return managementService.healthSummaries();
    }

    @PostMapping("/health/ping/{providerId}")
    public AiModelManagementService.HealthSummary ping(@PathVariable String providerId) {
        return healthService.ping(providerId);
    }
}
