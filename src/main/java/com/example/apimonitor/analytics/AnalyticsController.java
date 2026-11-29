package com.example.apimonitor.analytics;

import com.example.apimonitor.application.ApplicationService;
import com.example.apimonitor.auth.CustomUserDetails;
import com.example.apimonitor.monitor.MonitorService;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class AnalyticsController {

    private static final Duration MAX_RANGE = Duration.ofDays(30);

    private final AnalyticsRepository analytics;
    private final ApplicationService applications;
    private final MonitorService monitors;

    @GetMapping("/api/v1/analytics")
    public AnalyticsResponse summary(@AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(required = false) Long applicationId,
            @RequestParam(required = false) Long monitorId,
            @RequestParam(required = false) OffsetDateTime from,
            @RequestParam(required = false) OffsetDateTime to) {
        OffsetDateTime end = to == null ? OffsetDateTime.now(ZoneOffset.UTC) : to;
        OffsetDateTime start = from == null ? end.minusDays(1) : from;
        Duration range = Duration.between(start, end);
        if (range.isNegative() || range.isZero() || range.compareTo(MAX_RANGE) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a time range up to 30 days");
        }
        if (monitorId != null) {
            if (applicationId == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A monitor requires its application ID");
            }
            monitors.requireOwned(user.id(), applicationId, monitorId);
        } else if (applicationId != null) {
            applications.requireOwned(applicationId, user.id());
        }

        var summary = analytics.summarize(user.id(), applicationId, monitorId, start, end);
        return new AnalyticsResponse(start, end, summary);
    }

    public record AnalyticsResponse(OffsetDateTime from, OffsetDateTime to, AnalyticsRepository.Summary summary) {}
}
