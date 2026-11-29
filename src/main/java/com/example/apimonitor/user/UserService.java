package com.example.apimonitor.user;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public Account register(String email, String password) {
        validatePasswordBytes(password);
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        try {
            User user = users.save(new User(normalizedEmail, passwordEncoder.encode(password), Role.USER));
            return new Account(user.getId(), user.getEmail(), user.getRole(), user.isEnabled());
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
    }

    @Transactional
    public Account changeEnabled(Long id, boolean enabled) {
        User user = users.findById(id)
                .filter(account -> account.getRole() == Role.USER)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User account not found"));
        user.changeEnabled(enabled);
        return new Account(user.getId(), user.getEmail(), user.getRole(), user.isEnabled());
    }

    public static void validatePasswordBytes(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at most 72 UTF-8 bytes");
        }
    }

    public com.example.apimonitor.common.PageResponse<Account> list(int page) {
        var pageable = com.example.apimonitor.common.PageResponse.request(page, 20);
        return com.example.apimonitor.common.PageResponse.from(users.findAll(pageable)
                .map(user -> new Account(user.getId(), user.getEmail(), user.getRole(), user.isEnabled())));
    }

    public record Account(Long id, String email, Role role, boolean enabled) {}
}
