package com.nexus.desktop.model;

/**
 * Thread-safe singleton holding the active administrative session state, JWT token,
 * and user profile info for the desktop client.
 */
public class UserSession {
    private static volatile UserSession instance;

    private String token;
    private int userId;
    private String name;
    private String email;
    private String role;

    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) {
            synchronized (UserSession.class) {
                if (instance == null) {
                    instance = new UserSession();
                }
            }
        }
        return instance;
    }

    public synchronized void setSession(String token, int userId, String name, String email, String role) {
        this.token = token;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public synchronized void clear() {
        this.token = null;
        this.userId = 0;
        this.name = null;
        this.email = null;
        this.role = null;
    }

    public synchronized boolean isAuthenticated() {
        return token != null && !token.trim().isEmpty() && "ADMIN".equalsIgnoreCase(role);
    }

    public synchronized String getToken() { return token; }
    public synchronized int getUserId() { return userId; }
    public synchronized String getName() { return name != null ? name : "Administrator"; }
    public synchronized String getEmail() { return email != null ? email : ""; }
    public synchronized String getRole() { return role != null ? role : ""; }
}
