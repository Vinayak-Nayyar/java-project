package com.nexus.placement.controller;

import com.nexus.placement.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * REST controller for User Authentication: Registration and Login.
 * Maps to /api/auth.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService = new AuthService();

    /**
     * POST /api/auth/register - Registers a new user (STUDENT or ADMIN).
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> request) {
        String name = request.get("name") != null ? request.get("name").toString() : null;
        String email = request.get("email") != null ? request.get("email").toString() : null;
        String password = request.get("password") != null ? request.get("password").toString() : null;
        String role = request.get("role") != null ? request.get("role").toString() : "STUDENT";
        String phone = request.get("phone") != null ? request.get("phone").toString() : null;
        String branch = request.get("branch") != null ? request.get("branch").toString() : null;
        String rollNumber = request.get("rollNumber") != null ? request.get("rollNumber").toString() : null;

        BigDecimal cgpa = null;
        if (request.get("cgpa") != null) {
            try {
                cgpa = new BigDecimal(request.get("cgpa").toString());
            } catch (Exception ignored) {}
        }

        Integer gradYear = null;
        if (request.get("graduationYear") != null) {
            try {
                gradYear = Integer.parseInt(request.get("graduationYear").toString());
            } catch (Exception ignored) {}
        }

        Map<String, Object> result = authService.register(name, email, password, role, phone, branch, cgpa, gradYear, rollNumber,
                request.get("inviteCode") != null ? request.get("inviteCode").toString() : null);

        if (Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } else if (Boolean.TRUE.equals(result.get("duplicate"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * POST /api/auth/login - Authenticates user credentials with BCrypt verification.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> request) {
        String email = request.get("email") != null ? request.get("email").toString() : null;
        String password = request.get("password") != null ? request.get("password").toString() : null;

        Map<String, Object> result = authService.login(email, password);

        if (Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        }
    }
}
