package com.edupack.utilities.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** User-facing view of the AI models the caller may use. */
@RestController
@RequestMapping("/api/ai/models")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AiModelCatalogController {

    private final AiModelManagementService managementService;

    @GetMapping
    public List<AiModelManagementService.ModelOption> available(Authentication authentication) {
        return managementService.listModelsForUser(authentication);
    }
}
