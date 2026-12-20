package com.edupack.security.management.api;

import com.edupack.security.management.models.PasswordChangeRequest;
import com.edupack.security.management.services.PasswordChangeRequestService;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/security/password-change-requests")
@RequiredArgsConstructor
public class PasswordChangeRequestController {

    private final PasswordChangeRequestService service;
    private final UserRepository userRepository;

    @PostMapping("/request")
    public PasswordChangeRequest request(@RequestBody(required = false) Map<String, Object> body,
                                         Principal principal, HttpServletRequest request) {
        return service.request(principal == null ? null : principal.getName(),
                body == null ? null : str(body.get("reason")),
                clientIp(request), request.getHeader("User-Agent"));
    }

    @GetMapping("/my")
    public List<PasswordChangeRequest> my(Principal principal) {
        if (principal == null) return List.of();
        return service.listAll().stream()
                .filter(r -> r.getUsername() != null && r.getUsername().equalsIgnoreCase(principal.getName()))
                .toList();
    }

    @PostMapping("/{id}/confirm")
    public PasswordChangeRequest confirm(@PathVariable Long id, Principal principal, HttpServletRequest request) {
        return service.confirm(id, principal == null ? null : principal.getName(), clientIp(request), request.getHeader("User-Agent"));
    }

    @PostMapping("/{id}/cancel")
    public PasswordChangeRequest cancel(@PathVariable Long id, Principal principal, HttpServletRequest request) {
        return service.cancel(id, principal == null ? null : principal.getName(), clientIp(request), request.getHeader("User-Agent"));
    }

    @GetMapping
    public List<PasswordChangeRequest> all(Principal principal) {
        requireItOrAdmin(principal);
        return service.listAll();
    }

    @PostMapping("/{id}/approve")
    public PasswordChangeRequest approve(@PathVariable Long id, Principal principal, HttpServletRequest request) {
        requireItOrAdmin(principal);
        return service.approve(id, principal == null ? "IT" : principal.getName(), clientIp(request), request.getHeader("User-Agent"));
    }

    @PostMapping("/{id}/reject")
    public PasswordChangeRequest reject(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body,
                                        Principal principal, HttpServletRequest request) {
        requireItOrAdmin(principal);
        return service.reject(id, body == null ? null : str(body.get("reason")),
                principal == null ? "IT" : principal.getName(), clientIp(request), request.getHeader("User-Agent"));
    }

    private void requireItOrAdmin(Principal principal) {
        if (principal == null) throw new AccessDeniedException("Authentication is required");
        User user = userRepository.findByUsername(principal.getName()).orElse(null);
        boolean allowed = user != null && user.getUserGroups() != null && user.getUserGroups().stream()
                .anyMatch(group -> group.getName() != null
                        && (group.getName().equalsIgnoreCase("ADMIN") || group.getName().equalsIgnoreCase("IT_STAFF")));
        if (!allowed) throw new AccessDeniedException("Only IT personnel or administrators can manage password change requests");
    }

    @PostMapping("/complete")
    public Map<String, Object> complete(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return service.complete(str(body.get("username")), str(body.get("otp")), str(body.get("newPassword")),
                str(body.get("twoFactorCode")), clientIp(request), request.getHeader("User-Agent"));
    }

    private String str(Object value) {
        if (value == null) return null;
        String s = String.valueOf(value).trim();
        return s.isEmpty() ? null : s;
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) return forwarded.split(",")[0].trim();
        return request.getRemoteAddr();
    }
}
