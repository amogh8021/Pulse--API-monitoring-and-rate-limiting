package com.example.apimonitor.execution;

import com.example.apimonitor.common.PageResponse;
import com.example.apimonitor.monitor.Monitor;
import com.example.apimonitor.monitor.MonitorService;
import com.example.apimonitor.monitor.MonitorSecrets;
import com.example.apimonitor.operations.ExecutionRecorder;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ExecutionService {

    private final MonitorService monitors;
    private final ApprovedTargets approvedTargets;
    private final ApiCheckClient client;
    private final ExecutionRepository executions;
    private final ExecutionMapper mapper;
    private final ExecutionRecorder recorder;
    private final MonitorSecrets secrets;
    private final Set<Long> runningMonitors = ConcurrentHashMap.newKeySet();
    private final Semaphore executionSlots = new Semaphore(4);

    public ExecutionResponse run(Long ownerId, Long applicationId, Long monitorId) {
        Monitor monitor = monitors.requireOwned(ownerId, applicationId, monitorId);
        if (!monitor.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Monitor is disabled");
        }
        URI target = approvedTargets.requireApproved(monitor.getUrl());

        if (!executionSlots.tryAcquire()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "All execution slots are busy");
        }

        if (!runningMonitors.add(monitorId)) {
            executionSlots.release();
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Monitor is already running");
        }

        try {
            Execution execution = check(monitor, target);
            return mapper.toResponse(recorder.save(execution));
        } finally {
            runningMonitors.remove(monitorId);
            executionSlots.release();
        }
    }

    public PageResponse<ExecutionResponse> history(Long ownerId, Long applicationId, Long monitorId, Pageable pageable) {
        monitors.requireOwned(ownerId, applicationId, monitorId);
        return PageResponse.from(executions.findByMonitorId(monitorId, pageable).map(mapper::toResponse));
    }

    private Execution check(Monitor monitor, URI target) {
        Instant checkedAt = Instant.now();
        long started = System.nanoTime();
        Integer statusCode = null;
        ExecutionOutcome outcome;

        try {
            String token = monitor.getBearerCiphertext() == null ? null
                    : secrets.decrypt(monitor.getId(), monitor.getBearerCiphertext());
            var response = client.check(target, token);
            statusCode = response.statusCode();
            String contentType = response.contentType();
            String mediaType = contentType == null ? "" : contentType.split(";", 2)[0].strip();
            if (statusCode != monitor.getExpectedStatus()) {
                outcome = ExecutionOutcome.UNEXPECTED_STATUS;
            } else if (monitor.getExpectedMediaType() != null
                    && !monitor.getExpectedMediaType().equalsIgnoreCase(mediaType)) {
                outcome = ExecutionOutcome.UNEXPECTED_MEDIA_TYPE;
            } else {
                outcome = ExecutionOutcome.PASSED;
            }
        } catch (ResourceAccessException exception) {
            Throwable cause = exception.getMostSpecificCause();
            outcome = cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException
                    ? ExecutionOutcome.TIMEOUT : ExecutionOutcome.NETWORK_ERROR;
        }

        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
        if (outcome == ExecutionOutcome.PASSED && monitor.getMaxLatencyMs() != null
                && durationMs > monitor.getMaxLatencyMs()) {
            outcome = ExecutionOutcome.SLOW_RESPONSE;
        }
        return new Execution(monitor.getId(), checkedAt, durationMs, statusCode, outcome);
    }
}
