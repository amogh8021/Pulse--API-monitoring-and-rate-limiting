package com.example.apimonitor.application;

import com.example.apimonitor.common.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applications;
    private final ApplicationMapper mapper;

    public ApplicationResponse create(Long ownerId, String name) {
        MonitoredApplication application = applications.save(new MonitoredApplication(ownerId, name.strip()));
        return mapper.toResponse(application);
    }

    public PageResponse<ApplicationResponse> list(Long ownerId, Pageable pageable) {
        return PageResponse.from(applications.findByOwnerId(ownerId, pageable).map(mapper::toResponse));
    }

    public ApplicationResponse get(Long ownerId, Long applicationId) {
        return mapper.toResponse(requireOwned(applicationId, ownerId));
    }

    @Transactional
    public ApplicationResponse rename(Long ownerId, Long applicationId, String name) {
        MonitoredApplication application = requireOwned(applicationId, ownerId);
        application.rename(name.strip());
        return mapper.toResponse(application);
    }

    public MonitoredApplication requireOwned(Long applicationId, Long ownerId) {
        return applications.findByIdAndOwnerId(applicationId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }
}
