package com.nexus.desktop;

import com.nexus.desktop.model.AuthUser;
import com.nexus.desktop.util.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class SessionManagerTest {

    @BeforeEach
    public void setup() {
        SessionManager.getInstance().logout();
    }

    @Test
    public void testStudentSession() {
        AuthUser student = new AuthUser();
        student.setId(5);
        student.setName("Rohan Verma");
        student.setEmail("rohan@nexus.edu");
        student.setRole("STUDENT");
        student.setRollNumber("EC202308");
        student.setCgpa(new BigDecimal("8.75"));
        student.setToken("mock-jwt-token");

        AtomicBoolean notified = new AtomicBoolean(false);
        SessionManager.getInstance().addAuthListener(u -> {
            if (u != null) notified.set(true);
        });

        SessionManager.getInstance().setCurrentUser(student);

        assertTrue(SessionManager.getInstance().isAuthenticated());
        assertTrue(SessionManager.getInstance().isStudent());
        assertFalse(SessionManager.getInstance().isAdmin());
        assertEquals("Rohan Verma", SessionManager.getInstance().getCurrentUser().getName());
        assertEquals("8.75", SessionManager.getInstance().getCurrentUser().getCgpaFormatted());
        assertTrue(notified.get());

        SessionManager.getInstance().logout();
        assertFalse(SessionManager.getInstance().isAuthenticated());
    }

    @Test
    public void testAdminSession() {
        AuthUser admin = new AuthUser();
        admin.setId(1);
        admin.setName("Placement Admin");
        admin.setEmail("admin@nexus.edu");
        admin.setRole("ADMIN");
        admin.setToken("admin-jwt-token");

        SessionManager.getInstance().setCurrentUser(admin);

        assertTrue(SessionManager.getInstance().isAuthenticated());
        assertTrue(SessionManager.getInstance().isAdmin());
        assertFalse(SessionManager.getInstance().isStudent());
    }
}
