package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StudentDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String name;
    private String email;
    private String rollNumber;
    private String branch;
    private BigDecimal cgpa;
    private int graduationYear;
    private String phone;
    private String resumeUrl;
    private String placementStatus;

    public StudentDTO() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name != null ? name : "Student #" + id; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email != null ? email : ""; }
    public void setEmail(String email) { this.email = email; }

    public String getRollNumber() { return rollNumber != null ? rollNumber : "N/A"; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getBranch() { return branch != null ? branch : "General"; }
    public void setBranch(String branch) { this.branch = branch; }

    public BigDecimal getCgpa() { return cgpa != null ? cgpa : BigDecimal.ZERO; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }

    public int getGraduationYear() { return graduationYear; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }

    public String getPhone() { return phone != null ? phone : ""; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }

    public String getPlacementStatus() {
        return placementStatus != null ? placementStatus : "Active Candidate";
    }
    public void setPlacementStatus(String placementStatus) { this.placementStatus = placementStatus; }

    public String getCgpaFormatted() {
        return cgpa != null ? cgpa.toPlainString() : "0.00";
    }

    @Override
    public String toString() {
        return getName() + " (" + getRollNumber() + ", " + getBranch() + ")";
    }
}
