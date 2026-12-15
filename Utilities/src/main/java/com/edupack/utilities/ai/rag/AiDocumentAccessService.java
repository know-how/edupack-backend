package com.edupack.utilities.ai.rag;

import com.edupack.utilities.ai.tools.AiEntityRegistry;
import com.edupack.utilities.ai.tools.AiToolAccessDeniedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Document-level access control for the AI corpus.
 *
 * <ul>
 *   <li>PRIVATE — owner and admins.</li>
 *   <li>MODULE — everyone with read authority for the document's module
 *       (falls back to owner/admin when no module is set).</li>
 *   <li>ALL — every authenticated user.</li>
 *   <li>allowedRoles — an optional authority allow-list that grants access in
 *       addition to the visibility rule.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class AiDocumentAccessService {

    private final AiDocumentRepository documentRepository;
    private final AiEntityRegistry entityRegistry;

    public boolean canRead(AiDocument document, Authentication authentication) {
        if (document == null) {
            return false;
        }
        if (isAdmin(authentication)) {
            return true;
        }
        String actor = actor(authentication);
        if (document.getCreatedBy() != null && document.getCreatedBy().equals(actor)) {
            return true;
        }
        if (rolesMatch(document.getAllowedRoles(), authentication)) {
            return true;
        }
        String visibility = document.getVisibility() == null ? "PRIVATE" : document.getVisibility();
        return switch (visibility) {
            case "ALL" -> true;
            case "MODULE" -> document.getModule() != null
                    && !document.getModule().isBlank()
                    && entityRegistry.canRead(document.getModule(), authentication);
            default -> false;
        };
    }

    /**
     * Document ids the caller may retrieve. {@code null} means "all" (admin).
     */
    public Set<Long> readableDocumentIds(Authentication authentication) {
        if (isAdmin(authentication)) {
            return null;
        }
        return documentRepository.findByDeletedFalseOrderByCreatedDateDesc().stream()
                .filter(document -> canRead(document, authentication))
                .map(AiDocument::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public List<AiDocument> filterVisible(List<AiDocument> documents, Authentication authentication) {
        if (documents == null) {
            return List.of();
        }
        if (isAdmin(authentication)) {
            return documents;
        }
        return documents.stream().filter(document -> canRead(document, authentication)).toList();
    }

    public void requireRead(AiDocument document, Authentication authentication) {
        if (!canRead(document, authentication)) {
            throw new AiToolAccessDeniedException("You do not have access to this AI document.");
        }
    }

    public void requireManage(AiDocument document, Authentication authentication) {
        if (isAdmin(authentication)) {
            return;
        }
        String actor = actor(authentication);
        if (document.getCreatedBy() == null || !document.getCreatedBy().equals(actor)) {
            throw new AiToolAccessDeniedException("Only the owner or an administrator can manage this document.");
        }
    }

    public boolean isAdmin(Authentication authentication) {
        return AiEntityRegistry.isAdmin(authentication);
    }

    private boolean rolesMatch(String allowedRoles, Authentication authentication) {
        if (allowedRoles == null || allowedRoles.isBlank() || authentication == null) {
            return false;
        }
        Set<String> grants = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        for (String role : allowedRoles.split(",")) {
            String trimmed = role.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if ("*".equals(trimmed) || "ALL".equalsIgnoreCase(trimmed)) {
                return true;
            }
            boolean matched = grants.stream()
                    .anyMatch(grant -> grant.equals(trimmed) || grant.startsWith(trimmed + ":"));
            if (matched) {
                return true;
            }
        }
        return false;
    }

    private String actor(Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            return authentication.getName();
        }
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        return current == null || current.getName() == null ? "system" : current.getName();
    }
}
