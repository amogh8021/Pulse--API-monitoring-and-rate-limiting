package com.example.apimonitor.monitor;

import com.example.apimonitor.auth.CustomUserDetails;
import com.example.apimonitor.common.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications/{applicationId}/monitors")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitors;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MonitorResponse create(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long applicationId,
            @Valid @RequestBody CreateMonitorRequest request) {
        return monitors.create(user.id(), applicationId, request.name(), request.url(), request.expectedStatus());
    }

    @GetMapping
    public PageResponse<MonitorResponse> list(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long applicationId, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return monitors.list(user.id(), applicationId, PageResponse.request(page, size));
    }

    @GetMapping("/{monitorId}")
    public MonitorResponse get(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long applicationId, @PathVariable Long monitorId) {
        return monitors.get(user.id(), applicationId, monitorId);
    }

    @PutMapping("/{monitorId}/schedule")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void configure(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long applicationId, @PathVariable Long monitorId,
            @Valid @RequestBody ScheduleRequest request) {
        monitors.configure(user.id(), applicationId, monitorId, request.enabled(),
                request.intervalSeconds(), request.failureThreshold(), request.recoveryThreshold());
    }

    @PutMapping("/{monitorId}/credentials")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void credentials(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long applicationId,
            @PathVariable Long monitorId, @Valid @RequestBody CredentialRequest request) {
        monitors.setCredential(user.id(), applicationId, monitorId, request.bearerToken());
    }

    @DeleteMapping("/{monitorId}/credentials")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCredentials(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long applicationId,
            @PathVariable Long monitorId) {
        monitors.setCredential(user.id(), applicationId, monitorId, null);
    }

    @PutMapping("/{monitorId}/assertions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assertions(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long applicationId,
            @PathVariable Long monitorId, @Valid @RequestBody AssertionRequest request) {
        monitors.setAssertions(user.id(), applicationId, monitorId, request.maxLatencyMs(), request.expectedMediaType());
    }

    public record CredentialRequest(@NotBlank @Size(max = 4096)
            @Pattern(regexp = "[A-Za-z0-9._~+/=-]+") String bearerToken) {}

    public record AssertionRequest(@Min(1) @Max(30000) Integer maxLatencyMs,
            @Size(max = 127) @Pattern(regexp = "[A-Za-z0-9!#$&^_.+-]+/[A-Za-z0-9!#$&^_.+-]+")
            String expectedMediaType) {}

    public record ScheduleRequest(@NotNull Boolean enabled, @Min(60) @Max(86400) Integer intervalSeconds,
            @NotNull @Min(1) @Max(10) Integer failureThreshold, @Min(1) @Max(10) Integer recoveryThreshold) {}

    public record CreateMonitorRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 2048) String url,
            @NotNull @Min(200) @Max(599) Integer expectedStatus) {}
}
