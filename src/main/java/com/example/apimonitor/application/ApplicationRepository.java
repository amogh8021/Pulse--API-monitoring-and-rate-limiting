package com.example.apimonitor.application;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<MonitoredApplication, Long> {

    Page<MonitoredApplication> findByOwnerId(Long ownerId, Pageable pageable);

    Optional<MonitoredApplication> findByIdAndOwnerId(Long id, Long ownerId);
}
