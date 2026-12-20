package com.edupack.security.management;

import com.edupack.security.jwt.JwtTokenUtil;
import com.edupack.security.management.services.SecurityAuditService;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;

/**
 * Records every mutating API action (POST/PUT/PATCH/DELETE) with the actor,
 * module, route, outcome, status code and duration. Authentication events are
 * already written by AuthenticationService.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
public class AuditTrailFilter extends OncePerRequestFilter {

    private final SecurityAuditService auditService;
    private final UserRepository userRepository;
    private final JwtTokenUtil jwtTokenUtil;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path == null) return true;
        String method = request.getMethod() == null ? "GET" : request.getMethod().toUpperCase(Locale.ROOT);
        if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method)) return true;
        return !(path.startsWith("/api/") || path.startsWith("/v1/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long start = System.nanoTime();
        int status = 500;
        try {
            filterChain.doFilter(request, response);
            status = response.getStatus();
        } catch (Exception ex) {
            status = 500;
            throw ex;
        } finally {
            try {
                long durationMs = Math.max(0, (System.nanoTime() - start) / 1_000_000);
                String method = request.getMethod() == null ? "" : request.getMethod().toUpperCase(Locale.ROOT);
                String path = request.getRequestURI();
                String username = currentUsername(request);
                User user = username == null ? null : userRepository.findByUsername(username).orElse(null);
                String outcome = status >= 500 ? "FAILED" : status >= 400 ? "REJECTED" : "SUCCESS";
                String severity = status >= 500 ? "ERROR" : status >= 400 ? "WARN" : "INFO";
                String module = resolveModule(path);
                String action = describeAction(method, path);
                SecurityAuditService.AuditContext context = new SecurityAuditService.AuditContext(
                        module, action, method, path, status, durationMs, outcome, extractResourceId(path));
                auditService.log("API_" + method, severity, user, username == null ? "anonymous" : username,
                        clientIp(request), request.getHeader("User-Agent"),
                        method + " " + path + " -> " + status + " (" + durationMs + " ms)",
                        context);
            } catch (Exception ignored) {
                // Auditing must never break the business request.
            }
        }
    }

    private String currentUsername(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() != null
                && !(authentication.getPrincipal() instanceof String s && "anonymousUser".equals(s))) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof User user) return user.getUsername();
            return authentication.getName();
        }
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                return jwtTokenUtil.extractUsername(header.substring(7));
            } catch (Exception ignored) { }
        }
        return null;
    }

    private String resolveModule(String path) {
        if (path == null) return "System";
        String p = path.replaceFirst("^/api", "").replaceFirst("^/v1", "");
        String[] parts = p.split("/");
        for (String part : parts) {
            if (part == null || part.isBlank()) continue;
            String lower = part.toLowerCase(Locale.ROOT);
            if (lower.equals("security") || lower.equals("settings") || lower.equals("parameters")) continue;
            return part.replace('-', ' ');
        }
        return "System";
    }

    private String describeAction(String method, String path) {
        String lower = path == null ? "" : path.toLowerCase(Locale.ROOT);
        String action = switch (method) {
            case "POST" -> "Create / Execute";
            case "PUT" -> "Update";
            case "PATCH" -> "Modify";
            case "DELETE" -> "Delete";
            default -> method;
        };
        if (lower.contains("approve")) action = "Approve";
        else if (lower.contains("reject")) action = "Reject";
        else if (lower.contains("confirm")) action = "Confirm";
        else if (lower.contains("cancel")) action = "Cancel";
        else if (lower.contains("complete")) action = "Complete";
        else if (lower.contains("activate")) action = "Activate";
        else if (lower.contains("deactivate")) action = "Deactivate";
        else if (lower.contains("issue") || lower.contains("post")) action = "Issue / Post";
        else if (lower.contains("generate")) action = "Generate";
        return action + " · " + path;
    }

    private String extractResourceId(String path) {
        if (path == null) return null;
        String[] parts = path.split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            if (parts[i].matches("\\d+")) return parts[i];
        }
        return null;
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) return forwarded.split(",")[0].trim();
        return request.getRemoteAddr();
    }
}
