package com.nexus.desktop;

import com.nexus.desktop.service.ApiClient;
import com.nexus.desktop.service.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ApiClientTest {

    @Test
    public void testBaseUrlNormalization() {
        ApiClient client1 = new ApiClient("http://localhost:8080/");
        assertEquals("http://localhost:8080", client1.getBaseUrl());

        ApiClient client2 = new ApiClient("http://localhost:8080");
        assertEquals("http://localhost:8080", client2.getBaseUrl());
    }

    @Test
    public void testApiExceptionProperties() {
        ApiException ex = new ApiException(404, "Job not found", "{\"error\":\"not_found\"}");
        assertEquals(404, ex.getStatusCode());
        assertEquals("Job not found", ex.getMessage());
        assertEquals("{\"error\":\"not_found\"}", ex.getErrorBody());
        assertFalse(ex.isConnectionError());
        assertFalse(ex.isUnauthorized());

        ApiException authEx = new ApiException(401, "Unauthorized", null);
        assertTrue(authEx.isUnauthorized());

        ApiException connEx = new ApiException("Connection refused");
        assertTrue(connEx.isConnectionError());
    }
}
