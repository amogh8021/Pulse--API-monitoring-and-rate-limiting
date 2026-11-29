package com.example.apimonitor.execution;

import com.example.apimonitor.auth.CustomUserDetails;
import com.example.apimonitor.common.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications/{applicationId}/monitors/{monitorId}/executions")
@RequiredArgsConstructor
public class ExecutionController {

    private final ExecutionService executions;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExecutionResponse run(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long applicationId, @PathVariable Long monitorId) {
        return executions.run(user.id(), applicationId, monitorId);
    }

    @GetMapping
    public PageResponse<ExecutionResponse> history(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long applicationId, @PathVariable Long monitorId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return executions.history(user.id(), applicationId, monitorId, PageResponse.request(page, size));
    }
}
