package com.edupack.security.management.services;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks application availability over time so the audit module can report
 * downtime incidents and their duration.
 */
@Service
public class HealthMonitorService {

    private final Map<LocalDateTime, Long> responseSamples = new ConcurrentHashMap<>();
    private volatile String lastStatus = "UP";
    private volatile LocalDateTime lastCheckedAt;
    private volatile long lastResponseMs;
    private volatile LocalDateTime serviceStartedAt = LocalDateTime.now();
    private volatile String url = "http://127.0.0.1:8181/actuator/health";

    public void setServiceStartedAt(LocalDateTime startedAt) { this.serviceStartedAt = startedAt; }
    public LocalDateTime getServiceStartedAt() { return serviceStartedAt; }
    public String getLastStatus() { return lastStatus; }
    public LocalDateTime getLastCheckedAt() { return lastCheckedAt; }
    public long getLastResponseMs() { return lastResponseMs; }
    public String getUrl() { return url; }
    public void setUrl(String value) { if (value != null && !value.isBlank()) this.url = value; }

    public Map<String, Object> snapshot() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("status", lastStatus);
        map.put("lastCheckedAt", lastCheckedAt);
        map.put("lastResponseMs", lastResponseMs);
        map.put("serviceStartedAt", serviceStartedAt);
        map.put("url", url);
        return map;
    }

    public void record(boolean healthy, long responseMs, String details) {
        lastStatus = healthy ? "UP" : "DOWN";
        lastCheckedAt = LocalDateTime.now();
        lastResponseMs = Math.max(0, responseMs);
        responseSamples.put(lastCheckedAt, lastResponseMs);
        responseSamples.keySet().removeIf(t -> t.isBefore(lastCheckedAt.minusHours(2)));
        if (!healthy && details != null) {
            // details are persisted by the health service; kept in logs too
            org.slf4j.LoggerFactory.getLogger(HealthMonitorService.class).warn("Health check DOWN: {}", details);
        }
    }
}
