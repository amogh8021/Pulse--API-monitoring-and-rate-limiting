package com.example.apimonitor.execution;

import java.time.Instant;

public record ExecutionResponse(Long id, Long monitorId, Instant checkedAt, long durationMs,
                                Integer statusCode, ExecutionOutcome outcome) {}
