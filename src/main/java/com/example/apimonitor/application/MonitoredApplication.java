package com.example.apimonitor.application;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "applications")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class MonitoredApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false, length = 100)
    private String name;

    public MonitoredApplication(Long ownerId, String name) {
        this.ownerId = ownerId;
        this.name = name;
    }
    public void rename(String name) {
        this.name = name;
    }
}
