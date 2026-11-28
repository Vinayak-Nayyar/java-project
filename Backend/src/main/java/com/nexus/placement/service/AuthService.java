package com.nexus.placement.service;

import com.nexus.placement.dao.StudentDAO;
import com.nexus.placement.dao.StudentDAOImpl;
import com.nexus.placement.dao.UserDAO;
import com.nexus.placement.dao.UserDAOImpl;
import com.nexus.placement.model.Student;
import com.nexus.placement.model.User;
import com.nexus.placement.util.AppLogger;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Service managing user authentication, BCrypt password hashing,
 * registration validation, and session information delivery.
 */
@Service
public class AuthService {
    private final UserDAO userDAO = new UserDAOImpl();
    private final StudentDAO studentDAO = new StudentDAOImpl();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Registers a new user (STUDENT or ADMIN) with BCrypt-hashed password.
     */
    public Map<String, Object> register(String name, String email, String plainPassword,
                                        String role, String phone, String branch,
                                        BigDecimal cgpa, Integer graduationYear, String rollNumber) {
        Map<String, Object> response = new LinkedHashMap<>();

        // Validation
        if (name == null || name.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Full name is required.");
            return response;
        }

        if (email == null || !email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            response.put("success", false);
            response.put("message", "A valid email address is required.");
            return response;
        }

        if (plainPassword == null || plainPassword.length() < 6) {
            response.put("success", false);
            response.put("message", "Password must be at least 6 characters long.");
            return response;
        }

        String normalizedRole = (role != null && role.equalsIgnoreCase("ADMIN")) ? "ADMIN" : "STUDENT";
        String normalizedEmail = email.trim().toLowerCase();

        // Check for duplicate email
        if (userDAO.emailExists(normalizedEmail)) {
            AppLogger.warning("[AuthService] Registration rejected: Duplicate email " + normalizedEmail);
            response.put("success", false);
            response.put("duplicate", true);
            response.put("message", "An account with email " + normalizedEmail + " already exists.");
            return response;
        }

        // Hash password securely with BCrypt
        String hashedPassword = passwordEncoder.encode(plainPassword);

        if ("STUDENT".equals(normalizedRole)) {
            Student student = new Student();
            student.setName(name.trim());
            student.setEmail(normalizedEmail);
            student.setPassword(hashedPassword);
            student.setRole("STUDENT");
            student.setRollNumber(rollNumber != null && !rollNumber.trim().isEmpty()
                    ? rollNumber.trim()
                    : "CS" + System.currentTimeMillis() % 100000);
            student.setBranch(branch != null && !branch.trim().isEmpty() ? branch.trim() : "Computer Science & Engineering");
            student.setCgpa(cgpa != null ? cgpa : new BigDecimal("8.00"));
            student.setGraduationYear(graduationYear != null ? graduationYear : 2027);
            student.setPhone(phone != null ? phone.trim() : "+91-9876543210");
            student.setCollege("National Institute of Technology, Karnataka");
            student.setDegree("Bachelor of Technology (B.Tech)");
            student.setLocation("Bengaluru, Karnataka");

            int generatedStudentId = studentDAO.save(student);
            if (generatedStudentId > 0) {
                AppLogger.info("[AuthService] Registered new student: " + normalizedEmail + " (StudentID: " + generatedStudentId + ")");
                response.put("success", true);
                response.put("message", "Student registered successfully.");
                response.put("user", sanitizeUser(student, generatedStudentId));
                return response;
            }
        } else {
            User admin = new User();
            admin.setName(name.trim());
            admin.setEmail(normalizedEmail);
            admin.setPassword(hashedPassword);
            admin.setRole("ADMIN");

            int generatedUserId = userDAO.save(admin);
            if (generatedUserId > 0) {
                AppLogger.info("[AuthService] Registered new admin: " + normalizedEmail + " (UserID: " + generatedUserId + ")");
                response.put("success", true);
                response.put("message", "Administrator account created successfully.");
                response.put("user", sanitizeUser(admin, -1));
                return response;
            }
        }

        response.put("success", false);
        response.put("message", "Database error occurred during registration. Please try again.");
        return response;
    }

    /**
     * Authenticates user credentials, verifying BCrypt hash and logging attempt.
     */
    public Map<String, Object> login(String email, String plainPassword) {
        Map<String, Object> response = new LinkedHashMap<>();

        if (email == null || email.trim().isEmpty() || plainPassword == null || plainPassword.isEmpty()) {
            response.put("success", false);
            response.put("message", "Email and password are required.");
            return response;
        }

        String normalizedEmail = email.trim().toLowerCase();
        User user = userDAO.findByEmail(normalizedEmail);

        if (user == null) {
            AppLogger.warning("[AuthService] Login failed: User not found for email " + normalizedEmail);
            response.put("success", false);
            response.put("message", "Invalid email or password.");
            return response;
        }

        // Verify password against BCrypt hash
        boolean passwordMatches = passwordEncoder.matches(plainPassword, user.getPassword());
        if (!passwordMatches) {
            AppLogger.warning("[AuthService] Login failed: Incorrect password for user " + normalizedEmail);
            response.put("success", false);
            response.put("message", "Invalid email or password.");
            return response;
        }

        AppLogger.info("[AuthService] Login successful for " + normalizedEmail + " [Role: " + user.getRole() + "]");
        response.put("success", true);
        response.put("message", "Login successful.");

        // If user is student, fetch full profile details
        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            Student student = studentDAO.findByUserId(user.getId());
            if (student != null) {
                response.put("user", sanitizeUser(student, student.getStudentId()));
            } else {
                response.put("user", sanitizeUser(user, -1));
            }
        } else {
            response.put("user", sanitizeUser(user, -1));
        }

        return response;
    }

    /**
     * Sanitizes user object to guarantee plain-text or hashed passwords are NEVER returned to React.
     */
    private Map<String, Object> sanitizeUser(User user, int studentId) {
        Map<String, Object> safe = new LinkedHashMap<>();
        safe.put("id", user.getId());
        safe.put("name", user.getName());
        safe.put("email", user.getEmail());
        safe.put("role", user.getRole());

        if (user instanceof Student s) {
            safe.put("studentId", studentId > 0 ? studentId : s.getStudentId());
            safe.put("rollNumber", s.getRollNumber());
            safe.put("branch", s.getBranch());
            safe.put("cgpa", s.getCgpa());
            safe.put("graduationYear", s.getGraduationYear());
            safe.put("phone", s.getPhone());
            safe.put("resumeUrl", s.getResumeUrl());
            safe.put("college", s.getCollege());
            safe.put("degree", s.getDegree());
            safe.put("location", s.getLocation());
            safe.put("skills", s.getSkills());
        } else if (studentId > 0) {
            safe.put("studentId", studentId);
        }

        return safe;
    }
}
