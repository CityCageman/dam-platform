package com.dam.access.integration.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class CdcPollingScheduler {

    private final JdbcTemplate jdbc;
    private final IntegrationJobService jobService;

    public CdcPollingScheduler(JdbcTemplate jdbc, IntegrationJobService jobService) {
        this.jdbc = jdbc;
        this.jobService = jobService;
    }

    @Scheduled(initialDelayString = "${dam.integration.cdc-initial-delay-ms:30000}",
            fixedDelayString = "${dam.integration.cdc-interval-ms:30000}")
    public void poll() {
        try {
            List<Long> ids = jdbc.queryForList(
                    "SELECT id FROM dam_dap.integration_job WHERE source_type='CDC' AND status='ENABLED' AND deleted_at IS NULL ORDER BY id",
                    Long.class);
            for (Long id : ids) {
                try { jobService.triggerJob(id); }
                catch (Exception e) { log.warn("CDC 任务[{}]轮询触发失败: {}", id, e.getMessage()); }
            }
        } catch (Exception e) {
            log.debug("CDC 轮询扫描跳过: {}", e.getMessage());
        }
    }
}
