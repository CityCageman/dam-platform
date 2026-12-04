package com.dam.service.api.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class QuotaResetScheduler {

    private final JdbcTemplate jdbc;

    public QuotaResetScheduler(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(cron = "${dam.dsp.quota-daily-reset-cron:0 0 0 * * *}")
    public void resetDaily() {
        int n = jdbc.update("UPDATE dam_dsp.data_api_quota SET used_today=0,updated_at=CURRENT_TIMESTAMP");
        log.info("DSP 配额每日重置完成: {}", n);
    }

    @Scheduled(cron = "${dam.dsp.quota-monthly-reset-cron:0 0 0 1 * *}")
    public void resetMonthly() {
        int n = jdbc.update("UPDATE dam_dsp.data_api_quota SET used_month=0,updated_at=CURRENT_TIMESTAMP");
        log.info("DSP 配额每月重置完成: {}", n);
    }
}
