package com.nexus.desktop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.nexus.desktop.model.UserSession;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * Reusable HTTP client communicating with the NEXUS Spring Boot backend.
 * Provides connection timeouts, request timeouts, JSON serialization, and error wrapping.
 */
public class ApiClient {
    private static final String DEFAULT_BASE_URL = "http://localhost:8080";
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ApiClient() {
        this(System.getProperty("nexus.api.url",
                System.getenv().getOrDefault("NEXUS_API_BASE_URL", DEFAULT_BASE_URL)));
    }

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    // ==========================================
    // Core HTTP Operations
    // ==========================================

    public <T> T get(String endpoint, Class<T> responseType) {
        HttpRequest request = buildRequest(endpoint, "GET", null);
        return execute(request, responseType);
    }

    public <T> List<T> getList(String endpoint, Class<T> elementType) {
        HttpRequest request = buildRequest(endpoint, "GET", null);
        HttpResponse<String> response = send(request);
        handleErrors(response);
        try {
            return objectMapper.readValue(response.body(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (IOException e) {
            throw new ApiException("Failed to parse list response from " + endpoint + ": " + e.getMessage(), e);
        }
    }

    public <T> T getWithTypeRef(String endpoint, TypeReference<T> typeRef) {
        HttpRequest request = buildRequest(endpoint, "GET", null);
        HttpResponse<String> response = send(request);
        handleErrors(response);
        try {
            return objectMapper.readValue(response.body(), typeRef);
        } catch (IOException e) {
            throw new ApiException("Failed to parse response from " + endpoint + ": " + e.getMessage(), e);
        }
    }

    public <T> T post(String endpoint, Object body, Class<T> responseType) {
        HttpRequest request = buildRequest(endpoint, "POST", body);
        return execute(request, responseType);
    }

    public <T> T put(String endpoint, Object body, Class<T> responseType) {
        HttpRequest request = buildRequest(endpoint, "PUT", body);
        return execute(request, responseType);
    }

    public <T> T delete(String endpoint, Class<T> responseType) {
        HttpRequest request = buildRequest(endpoint, "DELETE", null);
        return execute(request, responseType);
    }

    // ==========================================
    // Internal Helper Methods
    // ==========================================

    private HttpRequest buildRequest(String endpoint, String method, Object body) {
        String cleanEndpoint = endpoint.startsWith("/") ? endpoint : "/" + endpoint;
        URI uri = URI.create(baseUrl + cleanEndpoint);

        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");

        // Attach Authorization token if available in current session
        String token = UserSession.getInstance().getToken();
        if (token != null && !token.trim().isEmpty()) {
            builder.header("Authorization", "Bearer " + token.trim());
        }

        HttpRequest.BodyPublisher bodyPublisher;
        if (body != null) {
            builder.header("Content-Type", "application/json");
            try {
                String json = objectMapper.writeValueAsString(body);
                bodyPublisher = HttpRequest.BodyPublishers.ofString(json);
            } catch (Exception e) {
                throw new ApiException("Failed to serialize request body: " + e.getMessage(), e);
            }
        } else {
            bodyPublisher = HttpRequest.BodyPublishers.noBody();
        }

        switch (method.toUpperCase()) {
            case "GET":
                builder.GET();
                break;
            case "POST":
                builder.POST(bodyPublisher);
                break;
            case "PUT":
                builder.PUT(bodyPublisher);
                break;
            case "DELETE":
                builder.DELETE();
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }

        return builder.build();
    }

    private <T> T execute(HttpRequest request, Class<T> responseType) {
        HttpResponse<String> response = send(request);
        handleErrors(response);

        if (responseType == null || responseType == Void.class) {
            return null;
        }

        if (responseType == String.class) {
            @SuppressWarnings("unchecked")
            T body = (T) response.body();
            return body;
        }

        try {
            return objectMapper.readValue(response.body(), responseType);
        } catch (IOException e) {
            throw new ApiException("Failed to parse JSON response from " + request.uri() + ": " + e.getMessage(), e);
        }
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (ConnectException e) {
            throw new ApiException("Could not connect to backend at " + baseUrl +
                    ". Please verify the Spring Boot application is running on port 8080.", e);
        } catch (IOException e) {
            throw new ApiException("Network communication error with " + request.uri() + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Request interrupted: " + e.getMessage(), e);
        }
    }

    private void handleErrors(HttpResponse<String> response) {
        int code = response.statusCode();
        if (code >= 200 && code < 300) {
            return;
        }

        String body = response.body();
        String message = "HTTP " + code;

        // Try extracting user-friendly message if JSON
        if (body != null && body.contains("\"message\"")) {
            try {
                var node = objectMapper.readTree(body);
                if (node.has("message")) {
                    message = node.get("message").asText();
                }
            } catch (Exception ignored) {}
        } else if (code == 401) {
            message = "Authentication required or session expired. Please log in again.";
        } else if (code == 403) {
            message = "Access denied: This action requires Administrator privileges.";
        } else if (code == 404) {
            message = "Requested resource was not found on the server.";
        } else if (code >= 500) {
            message = "Internal server error occurred on the backend.";
        }

        throw new ApiException(code, message, body);
    }
}
