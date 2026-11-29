package com.nexus.desktop.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.util.SessionManager;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class AuthService {
    private final ApiClient apiClient;

    public AuthService() {
        this(new ApiClient());
    }

    public AuthService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Authenticates with POST /api/auth/login.
     * Sets active SessionManager state upon success.
     */
    public boolean login(String email, String password) {
        Map<String, String> creds = new LinkedHashMap<>();
        creds.put("email", email);
        creds.put("password", password);

        @SuppressWarnings("unchecked")
        Map<String, Object> resp = apiClient.post("/api/auth/login", creds, Map.class);

        if (resp != null && Boolean.TRUE.equals(resp.get("success"))) {
            String token = (String) resp.get("token");

            @SuppressWarnings("unchecked")
            Map<String, Object> userMap = (Map<String, Object>) resp.get("user");
            ObjectMapper mapper = apiClient.getObjectMapper();
            AuthUser authUser = userMap != null ? mapper.convertValue(userMap, AuthUser.class) : new AuthUser();
            authUser.setToken(token);

            SessionManager.getInstance().setCurrentUser(authUser);
            return true;
        }
        return false;
    }

    /**
     * Registers a new student or admin via POST /api/auth/register.
     */
    public boolean register(String name, String email, String password, String role,
                            String phone, String branch, BigDecimal cgpa, Integer graduationYear,
                            String rollNumber, String inviteCode) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("email", email);
        payload.put("password", password);
        payload.put("role", role);
        payload.put("phone", phone);
        payload.put("branch", branch);
        payload.put("cgpa", cgpa);
        payload.put("graduationYear", graduationYear);
        payload.put("rollNumber", rollNumber);
        if (inviteCode != null && !inviteCode.trim().isEmpty()) {
            payload.put("inviteCode", inviteCode);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> resp = apiClient.post("/api/auth/register", payload, Map.class);

        if (resp != null && Boolean.TRUE.equals(resp.get("success"))) {
            String token = (String) resp.get("token");
            @SuppressWarnings("unchecked")
            Map<String, Object> userMap = (Map<String, Object>) resp.get("user");
            ObjectMapper mapper = apiClient.getObjectMapper();
            AuthUser authUser = userMap != null ? mapper.convertValue(userMap, AuthUser.class) : new AuthUser();
            authUser.setToken(token);
            SessionManager.getInstance().setCurrentUser(authUser);
            return true;
        }
        return false;
    }
}
