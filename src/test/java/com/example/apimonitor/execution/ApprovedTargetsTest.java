package com.example.apimonitor.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ApprovedTargetsTest {

    @Test
    void approvesOnlyTheExactConfiguredUrl() {
        String url = "https://example.com/health";
        ApprovedTargets targets = new ApprovedTargets(url);

        assertEquals(URI.create(url), targets.requireApproved(url));
        assertThrows(ResponseStatusException.class, () -> targets.requireApproved("https://example.com/other"));
        assertThrows(ResponseStatusException.class, () -> targets.requireApproved("https://elsewhere.example/health"));
    }

    @Test
    void rejectsConfiguredUrlsWithEmbeddedCredentials() {
        assertThrows(IllegalArgumentException.class,
                () -> new ApprovedTargets("https://user:password@example.com/health"));
    }
}
