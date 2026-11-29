package com.example.apimonitor.analytics;

import com.example.apimonitor.auth.CustomUserDetails;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class OverviewController {
    private final JdbcClient jdbc;

    @GetMapping("/api/v1/overview")
    public List<MonitorRow> overview(@AuthenticationPrincipal CustomUserDetails user) {
        return jdbc.sql("""
                SELECT m.id, a.id AS application_id, a.name AS application, m.name, m.url,
                    m.enabled, m.interval_seconds, m.expected_status, m.failure_threshold,
                    m.max_latency_ms, m.expected_media_type, e.duration_ms, e.outcome, e.checked_at,
                    EXISTS (SELECT 1 FROM incidents i WHERE i.monitor_id = m.id
                        AND i.resolved_at IS NULL) AS incident_open
                FROM applications a JOIN monitors m ON m.application_id = a.id
                LEFT JOIN LATERAL (
                    SELECT duration_ms, outcome, checked_at FROM executions
                    WHERE monitor_id = m.id ORDER BY id DESC LIMIT 1
                ) e ON true
                WHERE a.owner_id = :owner ORDER BY m.id DESC
                """).param("owner", user.id()).query((row, index) -> new MonitorRow(
                        row.getLong("id"), row.getLong("application_id"), row.getString("application"),
                        row.getString("name"), row.getString("url"), row.getBoolean("enabled"),
                        row.getObject("interval_seconds", Integer.class), row.getInt("expected_status"),
                        row.getInt("failure_threshold"), row.getObject("max_latency_ms", Integer.class),
                        row.getString("expected_media_type"), row.getObject("duration_ms", Long.class),
                        row.getString("outcome"), row.getObject("checked_at", OffsetDateTime.class),
                        row.getBoolean("incident_open"))).list();
    }

    @GetMapping("/api/v1/overview/latency")
    public List<LatencyBucket> latency(@AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "24") int hours) {
        if (hours != 1 && hours != 24 && hours != 168) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 1, 24, or 168 hours");
        }
        int bucketMinutes = switch (hours) {
            case 1 -> 5;
            case 24 -> 60;
            default -> 360;
        };
        return jdbc.sql("""
                SELECT date_bin(:minutes * interval '1 minute', e.checked_at,
                    timestamptz '2000-01-01 00:00:00+00') AS bucket,
                    round(avg(e.duration_ms))::bigint AS average_ms
                FROM applications a JOIN monitors m ON m.application_id = a.id
                JOIN executions e ON e.monitor_id = m.id
                WHERE a.owner_id = :owner AND e.checked_at >= now() - :hours * interval '1 hour'
                GROUP BY bucket ORDER BY bucket
                """).param("minutes", bucketMinutes).param("hours", hours).param("owner", user.id())
                .query((row, index) -> new LatencyBucket(row.getObject(1, OffsetDateTime.class), row.getLong(2))).list();
    }

    public record LatencyBucket(OffsetDateTime start, long averageMs) {}

    public record MonitorRow(long id, long applicationId, String application, String name, String url,
            boolean enabled, Integer intervalSeconds, int expectedStatus, int failureThreshold,
            Integer maxLatencyMs, String expectedMediaType, Long durationMs, String outcome,
            OffsetDateTime checkedAt, boolean incidentOpen) {}
}
