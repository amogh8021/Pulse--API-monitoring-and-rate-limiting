package com.example.apimonitor.monitor;

import com.example.apimonitor.application.ApplicationService;
import com.example.apimonitor.common.PageResponse;
import com.example.apimonitor.execution.ApprovedTargets;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MonitorService {

    private final ApplicationService applications;
    private final MonitorRepository monitors;
    private final MonitorMapper mapper;
    private final ApprovedTargets approvedTargets;
    private final JdbcClient jdbc;
    private final MonitorSecrets secrets;

    public MonitorResponse create(Long ownerId, Long applicationId, String name, String url, int expectedStatus) {
        applications.requireOwned(applicationId, ownerId);
        String approvedUrl = approvedTargets.requireApproved(url.strip()).toString();
        Monitor monitor = monitors.save(new Monitor(applicationId, name.strip(), approvedUrl, expectedStatus));
        return mapper.toResponse(monitor);
    }

    public PageResponse<MonitorResponse> list(Long ownerId, Long applicationId, Pageable pageable) {
        applications.requireOwned(applicationId, ownerId);
        return PageResponse.from(monitors.findByApplicationId(applicationId, pageable).map(mapper::toResponse));
    }

    public MonitorResponse get(Long ownerId, Long applicationId, Long monitorId) {
        return mapper.toResponse(requireOwned(ownerId, applicationId, monitorId));
    }

    @Transactional
    public void configure(Long ownerId, Long applicationId, Long monitorId, boolean enabled,
            Integer intervalSeconds, int failureThreshold, Integer recoveryThreshold) {
        requireOwned(ownerId, applicationId, monitorId);
        jdbc.sql("""
                UPDATE monitors SET enabled = :enabled, interval_seconds = :interval,
                    failure_threshold = :threshold, consecutive_failures = 0,
                    recovery_threshold = coalesce(:recoveryThreshold, recovery_threshold), consecutive_successes = 0,
                    next_check_at = CASE WHEN :enabled THEN now() + cast(:interval as integer) * interval '1 second' END
                WHERE id = :id
                """).param("enabled", enabled).param("interval", intervalSeconds, java.sql.Types.INTEGER)
                .param("recoveryThreshold", recoveryThreshold, java.sql.Types.INTEGER)
                .param("threshold", failureThreshold).param("id", monitorId).update();
    }

    public void setCredential(Long ownerId, Long applicationId, Long monitorId, String token) {
        Monitor monitor = requireOwned(ownerId, applicationId, monitorId);
        if (token != null && !"https".equals(approvedTargets.requireApproved(monitor.getUrl()).getScheme())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Credentials require an approved HTTPS URL");
        }
        String ciphertext = token == null ? null : secrets.encrypt(monitorId, token);
        jdbc.sql("UPDATE monitors SET bearer_ciphertext = :value WHERE id = :id")
                .param("value", ciphertext, java.sql.Types.VARCHAR).param("id", monitorId).update();
    }

    public void setAssertions(Long ownerId, Long applicationId, Long monitorId, Integer maxLatencyMs, String mediaType) {
        requireOwned(ownerId, applicationId, monitorId);
        jdbc.sql("UPDATE monitors SET max_latency_ms = :latency, expected_media_type = :media WHERE id = :id")
                .param("latency", maxLatencyMs, java.sql.Types.INTEGER)
                .param("media", mediaType, java.sql.Types.VARCHAR).param("id", monitorId).update();
    }

    public Monitor requireOwned(Long ownerId, Long applicationId, Long monitorId) {
        applications.requireOwned(applicationId, ownerId);
        return monitors.findByIdAndApplicationId(monitorId, applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Monitor not found"));
    }
}
