package com.edupack.utilities.ai;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@Validated
public class AiSearchController {

    private final AiSearchService aiSearchService;
    private final AiProviderClient providerClient;
    private final AiCatalogService catalogService;

    public AiSearchController(
            AiSearchService aiSearchService,
            AiProviderClient providerClient,
            AiCatalogService catalogService
    ) {
        this.aiSearchService = aiSearchService;
        this.providerClient = providerClient;
        this.catalogService = catalogService;
    }

    @GetMapping("/search")
    public List<AiSearchService.SearchResult> search(@RequestParam("q") String query,
                                                     @RequestParam(value = "limit", defaultValue = "5")
                                                     @Min(1) @Max(20) int limit) {
        return aiSearchService.search(query, limit);
    }

    @PostMapping("/index")
    public void index(@Valid @RequestBody AiIndexRequest request) {
        aiSearchService.indexEntity(request.id(), request.text());
    }

    @PostMapping("/chat")
    public AiSearchService.ChatResponse chat(@Valid @RequestBody AiChatRequest request) {
        int limit = request.limit() == null ? 5 : request.limit();
        return aiSearchService.chat(request.message(), limit);
    }

    @GetMapping("/provider")
    public AiProviderClient.ProviderStatus providerStatus() {
        return providerClient.status();
    }

    @PutMapping("/provider")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public AiProviderClient.ProviderStatus updateProvider(
            @Valid @RequestBody AiProviderSettingsRequest request
    ) {
        aiSearchService.updateProviderSettings(request);
        return providerClient.status();
    }

    @GetMapping("/providers")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public List<AiCatalogService.Provider> providers() {
        return catalogService.getProviders();
    }

    @PostMapping("/providers")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public AiCatalogService.Provider createProvider(
            @Valid @RequestBody AiProviderRegistrationRequest request
    ) {
        return catalogService.createProvider(request);
    }

    @PutMapping("/providers/{providerId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public AiCatalogService.Provider updateProvider(
            @PathVariable String providerId,
            @Valid @RequestBody AiProviderRegistrationRequest request
    ) {
        return catalogService.updateProvider(providerId, request);
    }

    @DeleteMapping("/providers/{providerId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public void deleteProvider(@PathVariable String providerId) {
        catalogService.deleteProvider(providerId);
    }

    @GetMapping("/providers/{providerId}/models")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public List<AiCatalogService.Model> models(@PathVariable String providerId) {
        return catalogService.getModels(providerId);
    }

    @PostMapping("/providers/{providerId}/models")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public AiCatalogService.Model createModel(
            @PathVariable String providerId,
            @Valid @RequestBody AiModelRegistrationRequest request
    ) {
        return catalogService.createModel(providerId, request);
    }

    @PutMapping("/providers/{providerId}/models/{modelId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public AiCatalogService.Model updateModel(
            @PathVariable String providerId,
            @PathVariable String modelId,
            @Valid @RequestBody AiModelRegistrationRequest request
    ) {
        return catalogService.updateModel(providerId, modelId, request);
    }

    @DeleteMapping("/providers/{providerId}/models/{modelId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ADMIN')")
    public void deleteModel(@PathVariable String providerId, @PathVariable String modelId) {
        catalogService.deleteModel(providerId, modelId);
    }
}
