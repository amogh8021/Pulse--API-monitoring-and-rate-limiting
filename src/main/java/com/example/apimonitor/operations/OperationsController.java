package com.example.apimonitor.operations;

import com.example.apimonitor.auth.CustomUserDetails;
import com.example.apimonitor.execution.ExecutionOutcome;
import com.example.apimonitor.monitor.MonitorService;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OperationsController {

    private final JdbcClient jdbc;
    private final MonitorService monitors;

    @GetMapping("/applications/{applicationId}/monitors/{monitorId}/incidents")
    public List<Incident> incidents(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable long applicationId, @PathVariable long monitorId,
            @RequestParam(defaultValue = "9223372036854775807") long before) {
        monitors.requireOwned(user.id(), applicationId, monitorId);
        return jdbc.sql("""
                SELECT id, opened_at, resolved_at, outcome FROM incidents
                WHERE monitor_id = :monitor AND id < :before ORDER BY id DESC LIMIT 50
                """).param("monitor", monitorId).param("before", before)
                .query((row, index) -> new Incident(row.getLong("id"),
                        row.getObject("opened_at", OffsetDateTime.class),
                        row.getObject("resolved_at", OffsetDateTime.class),
                        ExecutionOutcome.valueOf(row.getString("outcome")))).list();
    }

    @GetMapping("/notifications")
    public List<Notification> notifications(@AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "9223372036854775807") long before) {
        return jdbc.sql("""
                SELECT id, incident_id, event, created_at, read_at FROM notifications
                WHERE owner_id = :owner AND id < :before ORDER BY id DESC LIMIT 50
                """).param("owner", user.id()).param("before", before)
                .query((row, index) -> new Notification(row.getLong("id"), row.getLong("incident_id"),
                        row.getString("event"), row.getObject("created_at", OffsetDateTime.class),
                        row.getObject("read_at", OffsetDateTime.class))).list();
    }

    @PatchMapping("/notifications/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@AuthenticationPrincipal CustomUserDetails user, @PathVariable long id) {
        int updated = jdbc.sql("""
                UPDATE notifications SET read_at = coalesce(read_at, now())
                WHERE id = :id AND owner_id = :owner
                """).param("id", id).param("owner", user.id()).update();
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found");
        }
    }

    public record Incident(long id, OffsetDateTime openedAt, OffsetDateTime resolvedAt, ExecutionOutcome outcome) {}

    public record Notification(long id, long incidentId, String event, OffsetDateTime createdAt,
            OffsetDateTime readAt) {}
}
