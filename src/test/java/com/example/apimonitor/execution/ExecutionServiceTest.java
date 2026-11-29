package com.example.apimonitor.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.apimonitor.monitor.Monitor;
import com.example.apimonitor.monitor.MonitorService;
import com.example.apimonitor.operations.ExecutionRecorder;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

class ExecutionServiceTest {

    @Test
    void persistsTimeoutAsAFailedExecution() {
        String url = "https://example.com/health";
        MonitorService monitors = mock(MonitorService.class);
        Monitor monitor = mock(Monitor.class);
        ApiCheckClient client = mock(ApiCheckClient.class);
        ExecutionRepository executions = mock(ExecutionRepository.class);

        when(monitors.requireOwned(1L, 2L, 3L)).thenReturn(monitor);
        ExecutionRecorder recorder = mock(ExecutionRecorder.class);
        when(monitor.isEnabled()).thenReturn(true);
        when(monitor.getId()).thenReturn(3L);
        when(monitor.getUrl()).thenReturn(url);
        when(client.check(URI.create(url), null))
                .thenThrow(new ResourceAccessException("Timeout", new HttpTimeoutException("Timeout")));
        when(recorder.save(any(Execution.class))).thenAnswer(call -> {
            Execution execution = call.getArgument(0);
            assertEquals(3L, execution.getMonitorId());
            assertEquals(ExecutionOutcome.TIMEOUT, execution.getOutcome());
            return execution;
        });

        ExecutionService service = new ExecutionService(monitors, new ApprovedTargets(url), client,
                executions, new ExecutionMapperImpl(), recorder, null);

        assertEquals(ExecutionOutcome.TIMEOUT, service.run(1L, 2L, 3L).outcome());
    }
}
