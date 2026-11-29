package com.example.apimonitor.application;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ApplicationMapper {

    ApplicationResponse toResponse(MonitoredApplication application);
}
