package com.example.apimonitor.analytics;

import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AnalyticsRepository {

    private final JdbcClient jdbc;

    public Summary summarize(long ownerId, Long applicationId, Long monitorId, OffsetDateTime from,
            OffsetDateTime to) {
        String sql = """
                SELECT count(*) AS checks,
                       count(*) FILTER (WHERE e.outcome = 'PASSED') AS passed,
                       cast(avg(e.duration_ms) AS double precision) AS average_ms,
                       min(e.duration_ms) AS minimum_ms,
                       max(e.duration_ms) AS maximum_ms,
                       percentile_cont(0.5) WITHIN GROUP (ORDER BY e.duration_ms) AS median_ms,
                       percentile_cont(0.95) WITHIN GROUP (ORDER BY e.duration_ms) AS p95_ms,
                       percentile_cont(0.99) WITHIN GROUP (ORDER BY e.duration_ms) AS p99_ms
                FROM applications a
                JOIN monitors m ON m.application_id = a.id
                JOIN executions e ON e.monitor_id = m.id
                WHERE a.owner_id = :ownerId AND e.checked_at >= :from AND e.checked_at < :to
                """;
        if (applicationId != null) {
            sql += " AND a.id = :applicationId";
        }
        if (monitorId != null) {
            sql += " AND m.id = :monitorId";
        }

        var statement = jdbc.sql(sql).param("ownerId", ownerId).param("from", from).param("to", to);
        if (applicationId != null) {
            statement.param("applicationId", applicationId);
        }
        if (monitorId != null) {
            statement.param("monitorId", monitorId);
        }
        return statement.query((result, row) -> {
            long checks = result.getLong("checks");
            long passed = result.getLong("passed");
            return new Summary(checks, passed, checks - passed, checks == 0 ? null : 100.0 * passed / checks,
                    result.getObject("average_ms", Double.class), result.getObject("minimum_ms", Long.class),
                    result.getObject("maximum_ms", Long.class), result.getObject("median_ms", Double.class),
                    result.getObject("p95_ms", Double.class), result.getObject("p99_ms", Double.class));
        }).single();
    }

    public record Summary(long totalChecks, long successfulChecks, long failedChecks, Double availabilityPercent,
            Double averageMs, Long minimumMs, Long maximumMs, Double medianMs, Double p95Ms, Double p99Ms) {}
}
