package com.example.apimonitor.application;

import com.example.apimonitor.auth.CustomUserDetails;
import com.example.apimonitor.common.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applications;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse create(@AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody CreateApplicationRequest request) {
        return applications.create(user.id(), request.name());
    }

    @GetMapping
    public PageResponse<ApplicationResponse> list(@AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return applications.list(user.id(), PageResponse.request(page, size));
    }

    @GetMapping("/{applicationId}")
    public ApplicationResponse get(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long applicationId) {
        return applications.get(user.id(), applicationId);
    }

    @PutMapping("/{applicationId}")
    public ApplicationResponse rename(@AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long applicationId, @Valid @RequestBody CreateApplicationRequest request) {
        return applications.rename(user.id(), applicationId, request.name());
    }

    public record CreateApplicationRequest(@NotBlank @Size(max = 100) String name) {}
}
