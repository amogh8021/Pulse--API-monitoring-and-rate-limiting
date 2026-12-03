package com.example.apimonitor.operations;

import com.example.apimonitor.execution.Execution;
import com.example.apimonitor.execution.ExecutionOutcome;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MonitoringOperations {

    private final JdbcClient jdbc;

    @Value("${SMTP_ALERT_EMAIL:}")
    private String alertEmail;

    public List<DueMonitor> claimDue() {
        return jdbc.sql("""
                WITH due AS (
                    SELECT m.id, m.application_id, a.owner_id
                    FROM monitors m JOIN applications a ON a.id = m.application_id
                    JOIN users u ON u.id = a.owner_id
                    WHERE m.enabled AND u.enabled AND m.next_check_at <= now()
                    ORDER BY m.next_check_at, m.id
                    LIMIT 4 FOR UPDATE OF m SKIP LOCKED
                )
                UPDATE monitors m SET next_check_at = now() + m.interval_seconds * interval '1 second'
                FROM due WHERE m.id = due.id
                RETURNING m.id, m.application_id, due.owner_id
                """).query((row, index) -> new DueMonitor(row.getLong("id"),
                row.getLong("application_id"), row.getLong("owner_id"))).list();
    }

    @Transactional
    public void recordIncidentState(Execution execution) {
        OffsetDateTime checkedAt = execution.getCheckedAt().atOffset(ZoneOffset.UTC);
        boolean passed = execution.getOutcome() == ExecutionOutcome.PASSED;
        State state = jdbc.sql("""
                UPDATE monitors m
                SET consecutive_failures = CASE WHEN :passed THEN 0
                    ELSE least(m.consecutive_failures + 1, m.failure_threshold) END,
                    consecutive_successes = CASE WHEN :passed
                        THEN least(m.consecutive_successes + 1, m.recovery_threshold) ELSE 0 END
                FROM applications a WHERE m.id = :id AND a.id = m.application_id
                RETURNING m.consecutive_failures, m.failure_threshold,
                    m.consecutive_successes >= m.recovery_threshold AS recovered, a.owner_id
                """).param("passed", passed).param("id", execution.getMonitorId())
                .query((row, index) -> new State(row.getInt(1), row.getInt(2), row.getBoolean(3), row.getLong(4))).single();

        if (state.recovered()) {
            jdbc.sql("""
                    UPDATE incidents SET resolved_at = greatest(:checkedAt, opened_at)
                    WHERE monitor_id = :monitor AND resolved_at IS NULL RETURNING id
                    """).param("checkedAt", checkedAt).param("monitor", execution.getMonitorId())
                    .query(Long.class).optional().ifPresent(id -> notifyOwner(state.ownerId(), id, "RECOVERED"));
        } else if (!passed && state.failures() >= state.threshold()) {
            jdbc.sql("""
                    INSERT INTO incidents (monitor_id, opened_at, outcome)
                    VALUES (:monitor, :checkedAt, :outcome)
                    ON CONFLICT (monitor_id) WHERE resolved_at IS NULL DO NOTHING RETURNING id
                    """).param("monitor", execution.getMonitorId()).param("checkedAt", checkedAt)
                    .param("outcome", execution.getOutcome().name()).query(Long.class).optional()
                    .ifPresent(id -> notifyOwner(state.ownerId(), id, "OPENED"));
        }
    }

    private void notifyOwner(long ownerId, long incidentId, String event) {
        jdbc.sql("""
                INSERT INTO notifications (owner_id, incident_id, event, created_at, email_due_at)
                SELECT id, :incident, :event, now(), CASE WHEN email = :recipient THEN now() END
                FROM users WHERE id = :owner
                """).param("owner", ownerId).param("incident", incidentId).param("event", event).param("recipient", alertEmail).update();
    }

    public record DueMonitor(long monitorId, long applicationId, long ownerId) {}

    private record State(int failures, int threshold, boolean recovered, long ownerId) {}
}
