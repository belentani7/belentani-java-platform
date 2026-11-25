package com.belentani.platform.config;

import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CorsConfigTest {

    private MockHttpServletResponse preflight(String origin) throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/health");
        request.addHeader(HttpHeaders.ORIGIN, origin);
        request.addHeader(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET");

        MockHttpServletResponse response = new MockHttpServletResponse();
        new CorsConfig().corsFilter().doFilter(request, response, new MockFilterChain());
        return response;
    }

    @Test
    void allowsConfiguredOriginsForPreflightRequests() throws ServletException, IOException {
        MockHttpServletResponse response = preflight("https://belentani.com");

        assertEquals(200, response.getStatus());
        assertEquals("https://belentani.com",
            response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
        assertEquals("true",
            response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
    }

    @Test
    void rejectsOriginsOutsideTheAllowlist() throws ServletException, IOException {
        MockHttpServletResponse response = preflight("https://attacker.example");

        assertEquals(403, response.getStatus());
        assertNull(response.getHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }
}
