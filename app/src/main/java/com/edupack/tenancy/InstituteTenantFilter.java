package com.edupack.tenancy;

import com.edupack.commons.tenancy.TenantContext;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Resolves the active institute for each request. Clients can select a tenant
 * with the X-Institute-Id header; requests without it use the default tenant.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class InstituteTenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Long tenant = TenantContext.DEFAULT_INSTITUTE_ID;
        String header = request.getHeader("X-Institute-Id");
        if (header != null && !header.isBlank()) {
            try {
                long parsed = Long.parseLong(header.trim());
                if (parsed > 0) {
                    tenant = parsed;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        TenantContext.setInstituteId(tenant);
        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}

