package com.nexus.placement.controller;

import com.nexus.placement.dao.SkillDAO;
import com.nexus.placement.dao.SkillDAOImpl;
import com.nexus.placement.model.Skill;
import com.nexus.placement.model.Student;
import com.nexus.placement.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

// REST controller for Student Profiles, Academic Information, and Skills Catalogue.
// Maps to /api/students and /api/skills.
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StudentController {
    private final StudentService studentService = new StudentService();
    private final SkillDAO skillDAO = new SkillDAOImpl();

    // Retrieves all student records.
    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    // Retrieves a student by their student ID.
    @GetMapping("/students/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable int id) {
        Student student = studentService.getStudentById(id);
        if (student != null) {
            return ResponseEntity.ok(student);
        } else {
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("status", "NOT_FOUND");
            resp.put("message", "Student not found with ID: " + id);
            return ResponseEntity.status(404).body(resp);
        }
    }

    // Retrieves the predefined skill catalogue.
    @GetMapping("/skills")
    public ResponseEntity<Map<String, Object>> getSkillsCatalogue() {
        List<Skill> skills = skillDAO.findAll();
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("status", "SUCCESS");
        resp.put("total", skills.size());
        resp.put("skills", skills);
        return ResponseEntity.ok(resp);
    }

    // Gets a student's authoritative academic profile.
    @GetMapping("/students/profile/{userId}")
    public ResponseEntity<Map<String, Object>> getStudentProfile(@PathVariable int userId) {
        Student student = studentService.getStudentByUserId(userId);
        if (student == null) {
            student = studentService.getStudentById(userId);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        if (student != null) {
            resp.put("status", "SUCCESS");
            resp.put("student", student);
            return ResponseEntity.ok(resp);
        } else {
            resp.put("status", "NOT_FOUND");
            resp.put("message", "Student profile not found for user ID " + userId);
            return ResponseEntity.status(404).body(resp);
        }
    }

    // Updates a student's academic profile (CGPA, Branch, Grad Year, Skills, Resume).
    // Enforces HashSet deduplication of skills and 0-10 CGPA range validation.
    @PutMapping("/students/profile/{userId}")
    public ResponseEntity<Map<String, Object>> updateStudentProfile(
            @PathVariable int userId,
            @RequestBody Map<String, Object> payload) {

        Map<String, Object> result = studentService.updateStudentProfile(userId, payload);

        Map<String, Object> resp = new LinkedHashMap<>();
        if (Boolean.TRUE.equals(result.get("success"))) {
            resp.put("status", "SUCCESS");
            resp.put("message", result.get("message"));
            resp.put("student", result.get("student"));
            return ResponseEntity.ok(resp);
        } else {
            resp.put("status", "VALIDATION_ERROR");
            resp.put("message", result.get("message"));
            return ResponseEntity.badRequest().body(resp);
        }
    }
}
