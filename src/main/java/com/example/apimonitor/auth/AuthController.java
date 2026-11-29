package com.example.apimonitor.auth;

import com.example.apimonitor.user.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService users;
    private final AuthenticationManager authenticationManager;
    private final RefreshSessions sessions;

    @GetMapping("/me")
    public UserService.Account profile(
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails principal) {
        var user = principal.user();
        return new UserService.Account(user.getId(), user.getEmail(), user.getRole(), user.isEnabled());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserService.Account register(@Valid @RequestBody Credentials request) {
        return users.register(request.email(), request.password());
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody Credentials request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        UserService.validatePasswordBytes(request.password());
        try {
            var authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
            CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
            return sessions.issue(principal.user());
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
    }

    public record Credentials(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 72) String password) {}

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return sessions.rotate(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        sessions.revoke(request.refreshToken());
    }

    public record RefreshRequest(@NotBlank @Size(min = 43, max = 43) String refreshToken) {}

    public record TokenResponse(String accessToken, String tokenType, String refreshToken) {}
}
