package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String email;
    private String role; // "STUDENT" or "ADMIN"
    private String token;
    private String phone;
    private String branch;
    private BigDecimal cgpa;
    private Integer graduationYear;
    private String rollNumber;
    private Integer studentId;
    private String college = "National Institute of Technology";
    private String degree = "Bachelor of Technology (B.Tech)";
    private String location = "India";
    private String department;
    private String designation;
    private List<String> skills = new ArrayList<>();
    private String resumeUrl;
    private String resumeFileName;

    public AuthUser() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name != null ? name : "User"; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email != null ? email : ""; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role != null ? role.toUpperCase() : "STUDENT"; }
    public void setRole(String role) { this.role = role; }

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }
    public boolean isStudent() { return "STUDENT".equalsIgnoreCase(role); }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getPhone() { return phone != null ? phone : ""; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBranch() { return branch != null ? branch : "General Engineering"; }
    public void setBranch(String branch) { this.branch = branch; }

    public BigDecimal getCgpa() { return cgpa != null ? cgpa : BigDecimal.ZERO; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }

    public Integer getGraduationYear() { return graduationYear != null ? graduationYear : 2027; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }

    public String getRollNumber() { return rollNumber != null ? rollNumber : "N/A"; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public Integer getStudentId() { return studentId != null ? studentId : id; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills != null ? skills : new ArrayList<>(); }

    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }

    public String getResumeFileName() { return resumeFileName; }
    public void setResumeFileName(String resumeFileName) { this.resumeFileName = resumeFileName; }

    public String getCgpaFormatted() {
        return cgpa != null ? cgpa.toPlainString() : "0.00";
    }
}
