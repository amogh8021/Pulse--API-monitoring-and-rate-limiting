package com.example.apimonitor.ratelimit;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiRateLimitFilterTest {

    @Test
    void limitsLoginByRemoteAddressAndKeepsRegistrationSeparate() throws Exception {
        ApiRateLimitFilter filter = new ApiRateLimitFilter();
        for (int i = 0; i < 10; i++) {
            assertEquals(200, request(filter, "/api/v1/auth/login", "192.0.2.1", "198.51.100.1").getStatus());
        }

        var blocked = request(filter, "/api/v1/auth/login", "192.0.2.1", "198.51.100.2");
        assertEquals(429, blocked.getStatus());
        int retryAfter = Integer.parseInt(blocked.getHeader("Retry-After"));
        assertTrue(retryAfter >= 1 && retryAfter <= 60);

        var registration = request(filter, "/api/v1/auth/register", "192.0.2.1", "198.51.100.2");
        assertEquals(200, registration.getStatus());
        assertNull(registration.getHeader("Retry-After"));
        assertEquals(200, request(filter, "/api/v1/auth/login", "192.0.2.2", "198.51.100.2").getStatus());
    }

    private MockHttpServletResponse request(ApiRateLimitFilter filter, String path, String address,
            String forwardedAddress) throws Exception {
        var request = new MockHttpServletRequest("POST", path);
        request.setServletPath(path);
        request.setRemoteAddr(address);
        request.addHeader("X-Forwarded-For", forwardedAddress);
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }
}
