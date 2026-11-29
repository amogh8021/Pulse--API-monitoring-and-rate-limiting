package com.example.apimonitor.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class AdminController {

    private final UserService users;

    @GetMapping
    public com.example.apimonitor.common.PageResponse<UserService.Account> list(
            @RequestParam(defaultValue = "0") int page) {
        return users.list(page);
    }

    @PatchMapping("/{id}/status")
    public UserService.Account changeEnabled(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return users.changeEnabled(id, request.enabled());
    }

    public record StatusRequest(@NotNull Boolean enabled) {}
}
