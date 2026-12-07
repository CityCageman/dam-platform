package com.dam.platform.system.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TenantFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader("X-Tenant-Id");
            if (header != null && !header.isBlank()) {
                try { TenantContext.set(Long.parseLong(header.trim())); } catch (NumberFormatException ignored) { }
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
