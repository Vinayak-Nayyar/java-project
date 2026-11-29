package com.nexus.placement.service;

import com.nexus.placement.dao.SkillDAO;
import com.nexus.placement.dao.SkillDAOImpl;
import com.nexus.placement.dao.StudentDAO;
import com.nexus.placement.dao.StudentDAOImpl;
import com.nexus.placement.model.Skill;
import com.nexus.placement.model.Student;
import com.nexus.placement.util.AppLogger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * Service managing student profiles, academic detail validation,
 * resume links, and duplicate-free skill catalogue management (using HashSet).
 */
@Service
public class StudentService {
    private final StudentDAO studentDAO = new StudentDAOImpl();
    private final SkillDAO skillDAO = new SkillDAOImpl();

    /**
     * Retrieves the predefined skill catalogue from the database via SkillDAO.
     */
    public List<Skill> getSkillsCatalogue() {
        return skillDAO.findAll();
    }

    /**
     * Retrieves all students.
     */
    public List<Student> getAllStudents() {
        return studentDAO.findAll();
    }

    /**
     * Retrieves student profile by student table ID.
     */
    public Student getStudentById(int studentId) {
        return studentDAO.findById(studentId);
    }

    /**
     * Retrieves student profile by user_id.
     */
    public Student getStudentByUserId(int userId) {
        return studentDAO.findByUserId(userId);
    }

    /**
     * Updates student academic profile (CGPA, Branch, Skills, Resume link).
     * Requirements:
     * - Use HashSet<String> for skills to prevent duplicate skill entries.
     * - Validate CGPA between 0 and 10.
     */
    public Map<String, Object> updateStudentProfile(int userId, Map<String, Object> payload) {
        Map<String, Object> response = new LinkedHashMap<>();

        // 1. Validate CGPA between 0 and 10
        BigDecimal cgpa = null;
        if (payload.containsKey("cgpa") && payload.get("cgpa") != null) {
            try {
                cgpa = new BigDecimal(payload.get("cgpa").toString());
                if (cgpa.compareTo(BigDecimal.ZERO) < 0 || cgpa.compareTo(new BigDecimal("10.00")) > 0) {
                    response.put("success", false);
                    response.put("message", "CGPA must be between 0.00 and 10.00.");
                    return response;
                }
            } catch (Exception e) {
                response.put("success", false);
                response.put("message", "Invalid numeric value for CGPA.");
                return response;
            }
        }

        // 2. Validate graduation year if present
        Integer gradYear = null;
        if (payload.containsKey("graduationYear") && payload.get("graduationYear") != null) {
            try {
                gradYear = Integer.parseInt(payload.get("graduationYear").toString());
                if (gradYear < 2020 || gradYear > 2035) {
                    response.put("success", false);
                    response.put("message", "Graduation year must be between 2020 and 2035.");
                    return response;
                }
            } catch (Exception e) {
                response.put("success", false);
                response.put("message", "Invalid integer for graduation year.");
                return response;
            }
        }

        // 3. Prevent duplicate skill entries using HashSet<String>
        List<String> deduplicatedSkills = new ArrayList<>();
        if (payload.containsKey("skills") && payload.get("skills") instanceof List<?> rawSkills) {
            Set<String> uniqueSkillSet = new LinkedHashSet<>();
            for (Object obj : rawSkills) {
                if (obj != null && !obj.toString().trim().isEmpty()) {
                    uniqueSkillSet.add(obj.toString().trim());
                }
            }
            deduplicatedSkills = new ArrayList<>(uniqueSkillSet);
        }

        // 4. Retrieve or instantiate student
        Student student = studentDAO.findByUserId(userId);
        if (student == null) {
            student = studentDAO.findById(userId);
        }
        if (student == null) {
            student = new Student();
            student.setId(userId);
        }

        if (payload.containsKey("name") && payload.get("name") != null) {
            student.setName(payload.get("name").toString().trim());
        }
        if (payload.containsKey("branch") && payload.get("branch") != null) {
            student.setBranch(payload.get("branch").toString().trim());
        }
        if (cgpa != null) {
            student.setCgpa(cgpa);
        }
        if (gradYear != null) {
            student.setGraduationYear(gradYear);
        }
        if (payload.containsKey("phone") && payload.get("phone") != null) {
            student.setPhone(payload.get("phone").toString().trim());
        }
        if (payload.containsKey("resumeUrl") && payload.get("resumeUrl") != null) {
            student.setResumeUrl(payload.get("resumeUrl").toString().trim());
        }
        if (payload.containsKey("resumeFileName") && payload.get("resumeFileName") != null) {
            student.setResumeFileName(payload.get("resumeFileName").toString().trim());
        }
        if (payload.containsKey("college") && payload.get("college") != null) {
            student.setCollege(payload.get("college").toString().trim());
        }
        if (payload.containsKey("degree") && payload.get("degree") != null) {
            student.setDegree(payload.get("degree").toString().trim());
        }
        if (payload.containsKey("location") && payload.get("location") != null) {
            student.setLocation(payload.get("location").toString().trim());
        }

        if (!deduplicatedSkills.isEmpty() || payload.containsKey("skills")) {
            student.setSkills(deduplicatedSkills);
        }

        boolean updated = studentDAO.updateAcademicProfile(student);
        if (updated) {
            AppLogger.info("[StudentService] Profile updated successfully for user ID " + userId);
            response.put("success", true);
            response.put("message", "Academic profile and CGPA successfully updated.");
            response.put("student", student);
            return response;
        } else {
            response.put("success", false);
            response.put("message", "Failed to persist profile update to database.");
            return response;
        }
    }
}
