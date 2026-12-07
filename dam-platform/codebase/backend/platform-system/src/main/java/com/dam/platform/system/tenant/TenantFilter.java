package com.dam.platform.system.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TenantFilter extends OncePerRequestFilter {

    private final JdbcTemplate jdbc;

    public TenantFilter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            String header = request.getHeader("X-Tenant-Id");
            if (header != null && !header.isBlank()) {
                try {
                    long tenantId = Long.parseLong(header.trim());
                    Integer exists = jdbc.queryForObject("SELECT COUNT(*) FROM dam_dpm.sys_tenant WHERE id=? AND status='ACTIVE'", Integer.class, tenantId);
                    if (exists == null || exists == 0) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "租户不存在或未启用");
                        return;
                    }
                    TenantContext.set(tenantId);
                } catch (NumberFormatException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "租户ID格式不正确");
                    return;
                } catch (Exception ignored) { }
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
