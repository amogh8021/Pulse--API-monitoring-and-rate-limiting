package com.example.apimonitor.auth;

import com.example.apimonitor.user.User;
import com.example.apimonitor.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RefreshSessions {

    private final JdbcClient jdbc;
    private final UserRepository users;
    private final JwtService jwt;
    private final SecureRandom random = new SecureRandom();

    public AuthController.TokenResponse issue(User user) {
        byte[] secret = new byte[32];
        random.nextBytes(secret);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(secret);
        jdbc.sql("""
                INSERT INTO refresh_sessions (token_hash, user_id, expires_at)
                VALUES (:hash, :user, now() + interval '7 days')
                """).param("hash", hash(token)).param("user", user.getId()).update();
        return new AuthController.TokenResponse(jwt.issue(user.getEmail()), "Bearer", token);
    }

    @Transactional
    public AuthController.TokenResponse rotate(String token) {
        long userId = jdbc.sql("""
                DELETE FROM refresh_sessions WHERE token_hash = :hash AND expires_at > now()
                RETURNING user_id
                """).param("hash", hash(token)).query(Long.class).optional().orElseThrow(this::invalidSession);
        User user = users.findById(userId).filter(User::isEnabled).orElseThrow(this::invalidSession);
        return issue(user);
    }

    public void revoke(String token) {
        jdbc.sql("DELETE FROM refresh_sessions WHERE token_hash = :hash").param("hash", hash(token)).update();
    }

    @Scheduled(fixedDelay = 3_600_000)
    public void purgeExpired() {
        jdbc.sql("DELETE FROM refresh_sessions WHERE expires_at <= now()").update();
    }

    private ResponseStatusException invalidSession() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh session");
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 unavailable", exception);
        }
    }
}
