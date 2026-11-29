package com.nexus.desktop.config;

public class ApiConfig {
    public static final String DEFAULT_BASE_URL = "http://localhost:8080";

    public static String getBaseUrl() {
        return System.getProperty("nexus.api.url",
                System.getenv().getOrDefault("NEXUS_API_BASE_URL", DEFAULT_BASE_URL));
    }
}
