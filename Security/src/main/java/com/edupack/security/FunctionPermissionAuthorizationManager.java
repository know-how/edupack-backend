package com.edupack.security;

import com.edupack.usermanager.accesscontrol.accessRoutes.service.ModulePermissionSyncService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Enforces the function catalogue at the URL level: a non-admin caller must
 * hold the exact authority that the module permission sync generated for the
 * matched handler ({@code MODULE:METHOD:path}). Admin users bypass the check.
 */
@Component
@RequiredArgsConstructor
public class FunctionPermissionAuthorizationManager
        implements AuthorizationManager<RequestAuthorizationContext> {

    private final ModulePermissionSyncService permissionCatalogue;

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authenticationSupplier,
                                       RequestAuthorizationContext context) {
        Authentication authentication = authenticationSupplier.get();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return new AuthorizationDecision(false);
        }
        if (ModulePermissionSyncService.isAdmin(authentication)) {
            return new AuthorizationDecision(true);
        }

        HttpServletRequest request = context.getRequest();
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }

        Optional<String> required = permissionCatalogue.requiredAuthority(request.getMethod(), path);
        if (required.isEmpty()) {
            boolean allowed = !ModulePermissionSyncService.isProtectedApiPath(path)
                    || ModulePermissionSyncService.isPublicCataloguePath(path);
            return new AuthorizationDecision(allowed);
        }

        boolean granted = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(required.get()));
        return new AuthorizationDecision(granted);
    }
}
