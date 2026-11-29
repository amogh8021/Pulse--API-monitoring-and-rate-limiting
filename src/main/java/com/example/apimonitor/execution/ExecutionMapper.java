package com.example.apimonitor.execution;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ExecutionMapper {

    ExecutionResponse toResponse(Execution execution);
}
