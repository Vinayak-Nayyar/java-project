package com.nexus.placement.model;

import java.sql.Timestamp;

/**
 * Model class representing an Application submitted by a Student for a Job.
 * Maps to the applications table.
 */
public class Application {
    private int id;
    private int studentId;
    private int jobId;
    private Timestamp appliedDate;
    private String status; // "APPLIED", "SHORTLISTED", "REJECTED", "ACCEPTED"
    private String remarks;

    // Supplementary display fields populated via JOIN queries
    private String jobTitle;
    private String companyName;
    private java.math.BigDecimal salaryPackage;
    private String studentName;
    private String studentEmail;
    private java.math.BigDecimal studentCgpa;
    private String studentBranch;
    private String studentRollNumber;

    public Application() {
    }

    // Constructor without ID (for submitting new applications)
    public Application(int studentId, int jobId, String status, String remarks) {
        this.studentId = studentId;
        this.jobId = jobId;
        this.status = status;
        this.remarks = remarks;
    }

    // Full constructor
    public Application(int id, int studentId, int jobId, Timestamp appliedDate, String status, String remarks) {
        this.id = id;
        this.studentId = studentId;
        this.jobId = jobId;
        this.appliedDate = appliedDate;
        this.status = status;
        this.remarks = remarks;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public Timestamp getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(Timestamp appliedDate) {
        this.appliedDate = appliedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public java.math.BigDecimal getSalaryPackage() {
        return salaryPackage;
    }

    public void setSalaryPackage(java.math.BigDecimal salaryPackage) {
        this.salaryPackage = salaryPackage;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public java.math.BigDecimal getStudentCgpa() {
        return studentCgpa;
    }

    public void setStudentCgpa(java.math.BigDecimal studentCgpa) {
        this.studentCgpa = studentCgpa;
    }

    public String getStudentBranch() {
        return studentBranch;
    }

    public void setStudentBranch(String studentBranch) {
        this.studentBranch = studentBranch;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    @Override
    public String toString() {
        return "Application{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", jobId=" + jobId +
                ", appliedDate=" + appliedDate +
                ", status='" + status + '\'' +
                ", remarks='" + remarks + '\'' +
                '}';
    }
}
