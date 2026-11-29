package com.nexus.desktop.service;

import com.nexus.desktop.model.UserSession;

import java.util.LinkedHashMap;
import java.util.Map;

public class AuthApiService {
    private final ApiClient apiClient;

    public AuthApiService() {
        this(new ApiClient());
    }

    public AuthApiService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Authenticates an administrator against POST /api/auth/login.
     * Sets user session upon success.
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
            int userId = userMap != null && userMap.get("id") != null ? ((Number) userMap.get("id")).intValue() : 0;
            String name = userMap != null && userMap.get("name") != null ? userMap.get("name").toString() : "Admin";
            String userEmail = userMap != null && userMap.get("email") != null ? userMap.get("email").toString() : email;
            String role = userMap != null && userMap.get("role") != null ? userMap.get("role").toString() : "ADMIN";

            UserSession.getInstance().setSession(token, userId, name, userEmail, role);
            return true;
        }
        return false;
    }
}
