package com.nexus.desktop.service;

import com.nexus.desktop.model.Student;
import com.nexus.desktop.model.StudentDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentService {
    private final ApiClient apiClient;

    public StudentService() {
        this(new ApiClient());
    }

    public StudentService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<Student> getAllStudents() {
        List<StudentDTO> dtos = apiClient.getList("/api/students", StudentDTO.class);
        List<Student> list = new ArrayList<>();
        if (dtos != null) {
            for (StudentDTO d : dtos) {
                Student s = new Student();
                copyDto(d, s);
                list.add(s);
            }
        }
        return list;
    }

    public Student getStudentById(int id) {
        StudentDTO d = apiClient.get("/api/students/" + id, StudentDTO.class);
        if (d == null) return null;
        Student s = new Student();
        copyDto(d, s);
        return s;
    }

    public Student getStudentProfile(int userId) {
        @SuppressWarnings("unchecked")
        Map<String, Object> resp = apiClient.get("/api/students/profile/" + userId, Map.class);
        if (resp != null && resp.containsKey("student")) {
            return apiClient.getObjectMapper().convertValue(resp.get("student"), Student.class);
        }
        return null;
    }

    public boolean updateStudentProfile(int userId, Map<String, Object> payload) {
        @SuppressWarnings("unchecked")
        Map<String, Object> resp = apiClient.put("/api/students/profile/" + userId, payload, Map.class);
        return resp != null && "SUCCESS".equalsIgnoreCase(String.valueOf(resp.get("status")));
    }

    private void copyDto(StudentDTO src, Student dest) {
        dest.setId(src.getId());
        dest.setUserId(src.getUserId());
        dest.setName(src.getName());
        dest.setEmail(src.getEmail());
        dest.setRollNumber(src.getRollNumber());
        dest.setBranch(src.getBranch());
        dest.setCgpa(src.getCgpa());
        dest.setGraduationYear(src.getGraduationYear());
        dest.setPhone(src.getPhone());
        dest.setResumeUrl(src.getResumeUrl());
        dest.setPlacementStatus(src.getPlacementStatus());
    }
}
