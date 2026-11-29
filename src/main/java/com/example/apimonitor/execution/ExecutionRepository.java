package com.example.apimonitor.execution;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExecutionRepository extends JpaRepository<Execution, Long> {

    Page<Execution> findByMonitorId(Long monitorId, Pageable pageable);
}
