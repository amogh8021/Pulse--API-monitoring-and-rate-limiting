package com.example.apimonitor.monitor;

import java.util.Base64;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MonitorSecretsTest {

    @Test
    void encryptsWithRandomizedCiphertextBoundToTheMonitor() {
        MonitorSecrets secrets = new MonitorSecrets(Base64.getEncoder().encodeToString(new byte[32]));
        String token = "example-token";
        String encrypted = secrets.encrypt(10, token);

        assertEquals(token, secrets.decrypt(10, encrypted));
        assertNotEquals(encrypted, secrets.encrypt(10, token));
        assertThrows(IllegalStateException.class, () -> secrets.decrypt(11, encrypted));
    }
}
