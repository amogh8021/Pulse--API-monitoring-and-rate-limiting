package com.example.apimonitor.monitor;

public record MonitorResponse(Long id, Long applicationId, String name, String url, int expectedStatus,
        boolean enabled, Integer intervalSeconds, int failureThreshold, Integer maxLatencyMs, String expectedMediaType) {}
