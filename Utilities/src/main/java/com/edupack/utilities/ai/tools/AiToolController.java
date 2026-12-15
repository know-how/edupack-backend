package com.edupack.utilities.ai.tools;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Read-only AI tool surface for the school-management assistant.
 *
 * <p>Everything here is read-only: tools, catalogue, entity description,
 * invocation and chat. There are deliberately no create/update/delete
 * endpoints. Access is authenticated (the security chain additionally requires
 * the {@code UTILITIES:...} route authority for non-admins), and each data
 * tool re-checks the caller's module read authority.
 */
@RestController
@RequestMapping("/api/ai/tools")
@Validated
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AiToolController {

    private final AiToolService toolService;
    private final AiSystemCatalogService catalogService;
    private final AiToolChatService chatService;

    /** Tools available to the current user (data tools require read access). */
    @GetMapping
    public List<AiToolDefinition> tools(Authentication authentication) {
        return toolService.toolsFor(authentication);
    }

    /** Modules and entities the current user may ask about. */
    @GetMapping("/system")
    public AiSystemCatalogService.SystemOverview system(Authentication authentication) {
        return catalogService.overview(authentication);
    }

    @GetMapping("/entities")
    public List<AiSystemCatalogService.EntitySummary> entities(Authentication authentication) {
        return catalogService.entities(authentication);
    }

    @GetMapping("/entities/{entity}")
    public AiSystemCatalogService.EntityDetails describe(@PathVariable String entity,
                                                         Authentication authentication) {
        return catalogService.describe(entity, authentication);
    }

    /** Invoke one read-only tool directly (e.g. from a UI report builder). */
    @PostMapping("/invoke")
    public AiToolResult invoke(@Valid @RequestBody AiToolRequest request,
                               Authentication authentication) {
        return toolService.invoke(request, authentication);
    }

    /** Ask a question; the assistant may call read-only tools to answer. */
    @PostMapping("/chat")
    public AiToolChatService.ChatAnswer chat(@Valid @RequestBody AiToolChatRequest request,
                                             Authentication authentication) {
        return chatService.chat(request.message(), authentication);
    }
}
