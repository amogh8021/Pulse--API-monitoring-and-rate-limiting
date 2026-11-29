package com.example.apimonitor.monitor;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitorRepository extends JpaRepository<Monitor, Long> {

    Page<Monitor> findByApplicationId(Long applicationId, Pageable pageable);

    Optional<Monitor> findByIdAndApplicationId(Long id, Long applicationId);
}
