package com.example.apimonitor.monitor;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class MonitorSecrets {

    private static final int NONCE_BYTES = 12;
    private final SecureRandom random = new SecureRandom();
    private final byte[] key;

    public MonitorSecrets(@Value("${MONITOR_ENCRYPTION_KEY:}") String configuredKey) {
        key = Base64.getDecoder().decode(configuredKey);
        if (key.length != 0 && key.length != 32) {
            throw new IllegalArgumentException("MONITOR_ENCRYPTION_KEY must encode 32 bytes");
        }
    }

    public String encrypt(long monitorId, String token) {
        byte[] nonce = new byte[NONCE_BYTES];
        random.nextBytes(nonce);
        byte[] ciphertext = crypt(Cipher.ENCRYPT_MODE, monitorId, nonce, token.getBytes(StandardCharsets.UTF_8));
        byte[] payload = Arrays.copyOf(nonce, NONCE_BYTES + ciphertext.length);
        System.arraycopy(ciphertext, 0, payload, NONCE_BYTES, ciphertext.length);
        return Base64.getEncoder().encodeToString(payload);
    }

    public String decrypt(long monitorId, String encoded) {
        byte[] payload = Base64.getDecoder().decode(encoded);
        byte[] plaintext = crypt(Cipher.DECRYPT_MODE, monitorId, Arrays.copyOf(payload, NONCE_BYTES),
                Arrays.copyOfRange(payload, NONCE_BYTES, payload.length));
        return new String(plaintext, StandardCharsets.UTF_8);
    }

    private byte[] crypt(int mode, long monitorId, byte[] nonce, byte[] input) {
        if (key.length == 0) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Monitor credential storage is disabled");
        }
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
            cipher.updateAAD(Long.toString(monitorId).getBytes(StandardCharsets.UTF_8));
            return cipher.doFinal(input);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Monitor credential could not be processed", exception);
        }
    }
}
