package com.example.apimonitor.operations;

import com.example.apimonitor.execution.ExecutionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MonitorScheduler {

    private static final Logger LOG = LoggerFactory.getLogger(MonitorScheduler.class);
    private final MonitoringOperations monitoring;
    private final ExecutionService executions;

    @Scheduled(fixedDelay = 5_000, initialDelay = 5_000)
    public void runDueChecks() {
        for (var monitor : monitoring.claimDue()) {
            try {
                executions.run(monitor.ownerId(), monitor.applicationId(), monitor.monitorId());
            } catch (RuntimeException exception) {
                LOG.warn("Scheduled check skipped for monitor {} ({})",
                        monitor.monitorId(), exception.getClass().getSimpleName());
            }
        }
    }
}
