package com.example.apimonitor.monitor;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MonitorMapper {

    MonitorResponse toResponse(Monitor monitor);
}
