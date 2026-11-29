package com.nexus.desktop.util;

import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.model.UserSession;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Centralized session manager holding the logged-in AuthUser profile, JWT token,
 * and dispatching notifications on login/logout state changes.
 */
public class SessionManager {
    private static volatile SessionManager instance;

    private AuthUser currentUser;
    private final List<Consumer<AuthUser>> authListeners = new ArrayList<>();

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager();
                }
            }
        }
        return instance;
    }

    public synchronized void setCurrentUser(AuthUser user) {
        this.currentUser = user;
        if (user != null) {
            UserSession.getInstance().setSession(
                    user.getToken(), user.getId(), user.getName(), user.getEmail(), user.getRole()
            );
        } else {
            UserSession.getInstance().clear();
        }
        notifyListeners();
    }

    public synchronized AuthUser getCurrentUser() {
        return currentUser;
    }

    public synchronized boolean isAuthenticated() {
        return currentUser != null && currentUser.getToken() != null && !currentUser.getToken().trim().isEmpty();
    }

    public synchronized boolean isAdmin() {
        return isAuthenticated() && currentUser.isAdmin();
    }

    public synchronized boolean isStudent() {
        return isAuthenticated() && currentUser.isStudent();
    }

    public synchronized void logout() {
        setCurrentUser(null);
    }

    public synchronized void addAuthListener(Consumer<AuthUser> listener) {
        if (listener != null) {
            authListeners.add(listener);
        }
    }

    private void notifyListeners() {
        for (Consumer<AuthUser> l : authListeners) {
            try {
                l.accept(currentUser);
            } catch (Exception ignored) {}
        }
    }
}
