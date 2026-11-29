package com.nexus.desktop.service;

import com.nexus.desktop.model.StudentDTO;

import java.util.List;

public class StudentApiService {
    private final ApiClient apiClient;

    public StudentApiService() {
        this(new ApiClient());
    }

    public StudentApiService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<StudentDTO> getAllStudents() {
        return apiClient.getList("/api/students", StudentDTO.class);
    }

    public StudentDTO getStudentById(int id) {
        return apiClient.get("/api/students/" + id, StudentDTO.class);
    }
}
