package com.dam.platform.observability.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class LogFileCollector {

    private final JdbcTemplate jdbc;
    private final Map<String, Long> offsets = new ConcurrentHashMap<>();

    /** 格式：service=/path/to/file.log，多个用逗号分隔。 */
    @Value("${dam.observability.log-files:}")
    private String logFiles;

    public LogFileCollector(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(initialDelayString = "${dam.observability.log-initial-delay-ms:60000}",
            fixedDelayString = "${dam.observability.log-interval-ms:60000}")
    public void scheduled() {
        try { run(); } catch (Exception e) { log.warn("日志采集失败: {}", e.getMessage()); }
    }

    public int run() {
        if (logFiles == null || logFiles.isBlank()) return 0;
        int count = 0;
        for (String item : logFiles.split(",")) {
            String value = item.trim();
            int split = value.indexOf('=');
            if (split <= 0) continue;
            String service = value.substring(0, split).trim();
            Path file = Path.of(value.substring(split + 1).trim());
            if (!Files.isRegularFile(file)) continue;
            try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
                long offset = offsets.getOrDefault(service, 0L);
                if (raf.length() < offset) offset = 0;
                raf.seek(offset);
                String line;
                int lines = 0;
                while ((line = raf.readLine()) != null && lines < 1000) {
                    String text = new String(line.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
                    String level = text.toUpperCase(Locale.ROOT).contains("ERROR") ? "ERROR"
                            : text.toUpperCase(Locale.ROOT).contains("WARN") ? "WARN" : "INFO";
                    jdbc.update("INSERT INTO dam_obs.obs_log(service_name,log_level,message) VALUES(?,?,?)", service, level, text);
                    lines++;
                    count++;
                }
                offsets.put(service, raf.getFilePointer());
            } catch (Exception e) {
                log.warn("日志文件读取失败: {} - {}", file, e.getMessage());
            }
        }
        return count;
    }
}
