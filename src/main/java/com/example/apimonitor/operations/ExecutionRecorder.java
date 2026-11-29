package com.example.apimonitor.operations;

import com.example.apimonitor.execution.Execution;
import com.example.apimonitor.execution.ExecutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExecutionRecorder {

    private final ExecutionRepository executions;
    private final MonitoringOperations operations;

    @Transactional
    public Execution save(Execution result) {
        Execution execution = executions.save(result);
        operations.recordIncidentState(execution);
        return execution;
    }
}
