package com.example.apimonitor.monitor;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "monitors")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Monitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long applicationId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(nullable = false)
    private int expectedStatus;

    @Column(nullable = false)
    private boolean enabled = true;

    private Integer intervalSeconds;

    @Column(nullable = false)
    private int failureThreshold = 2;

    @Column(nullable = false)
    private int recoveryThreshold = 1;

    private String bearerCiphertext;
    private Integer maxLatencyMs;
    private String expectedMediaType;

    public Monitor(Long applicationId, String name, String url, int expectedStatus) {
        this.applicationId = applicationId;
        this.name = name;
        this.url = url;
        this.expectedStatus = expectedStatus;
    }
}
