package com.example.apimonitor.execution;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "executions")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Execution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long monitorId;

    @Column(nullable = false)
    private Instant checkedAt;

    @Column(nullable = false)
    private long durationMs;

    private Integer statusCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExecutionOutcome outcome;

    public Execution(Long monitorId, Instant checkedAt, long durationMs, Integer statusCode, ExecutionOutcome outcome) {
        this.monitorId = monitorId;
        this.checkedAt = checkedAt;
        this.durationMs = durationMs;
        this.statusCode = statusCode;
        this.outcome = outcome;
    }
}
