package com.edupack.utilities.ai;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin API for AI runtime settings: inspect effective values and their source,
 * validate/apply partial updates, backup/restore, reset and audit.
 */
@RestController
@RequestMapping("/api/admin/ai/settings")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
public class AiSettingsController {

    private final AiSettingsService settingsService;

    @GetMapping
    public AiSettingsService.SettingsView effective() {
        return settingsService.effectiveView();
    }

    @PatchMapping
    public AiSettingsService.ApplyResult update(@Valid @RequestBody AiSettingsUpdateRequest request,
                                                Authentication authentication) {
        return settingsService.update(request.values(), authentication);
    }

    @PostMapping("/test")
    public Map<String, Object> validate(@Valid @RequestBody AiSettingsUpdateRequest request) {
        List<String> errors = settingsService.validateOnly(request.values());
        return Map.of("valid", errors.isEmpty(), "errors", errors);
    }

    @GetMapping("/audit")
    public List<AiSettingsService.AuditEntry> audit(
            @RequestParam(defaultValue = "50") int limit) {
        return settingsService.audit(limit);
    }

    @GetMapping("/backup")
    public Map<String, Object> backup() {
        return settingsService.backup();
    }

    @PostMapping("/restore")
    public AiSettingsService.ApplyResult restore(@RequestBody Map<String, Object> body,
                                                 Authentication authentication) {
        return settingsService.restore(body, authentication);
    }

    @PostMapping("/reset")
    public AiSettingsService.ApplyResult reset(Authentication authentication) {
        return settingsService.reset(authentication);
    }
}
