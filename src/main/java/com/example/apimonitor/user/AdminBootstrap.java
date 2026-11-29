package com.example.apimonitor.user;

import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminBootstrap(UserRepository users, PasswordEncoder passwordEncoder,
            @Value("${app.admin-email}") String email, @Value("${app.admin-password}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (email.isEmpty() && password.isEmpty()) {
            return;
        }
        if (email.isEmpty() || password.isBlank() || password.length() < 8) {
            throw new IllegalArgumentException("Set both admin credentials and use at least eight password characters");
        }
        UserService.validatePasswordBytes(password);
        var existingUser = users.findByEmail(email);
        if (existingUser.isPresent()) {
            if (existingUser.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException("The configured admin email belongs to a regular user");
            }
            return;
        }
        users.save(new User(email, passwordEncoder.encode(password), Role.ADMIN));
    }
}
