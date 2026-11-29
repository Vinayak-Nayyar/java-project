package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ApplicationDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int studentId;
    private int jobId;
    private Timestamp appliedDate;
    private String status; // "APPLIED", "SHORTLISTED", "REJECTED", "ACCEPTED", "INTERVIEW_SCHEDULED"
    private String remarks;

    // Joined fields from backend queries
    private String jobTitle;
    private String companyName;
    private BigDecimal salaryPackage;
    private String studentName;
    private String studentEmail;
    private BigDecimal studentCgpa;
    private String studentBranch;
    private String studentRollNumber;

    public ApplicationDTO() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getJobId() { return jobId; }
    public void setJobId(int jobId) { this.jobId = jobId; }

    public Timestamp getAppliedDate() { return appliedDate; }
    public void setAppliedDate(Timestamp appliedDate) { this.appliedDate = appliedDate; }

    public String getStatus() { return status != null ? status : "APPLIED"; }
    public void setStatus(String status) { this.status = status; }

    public String getRemarks() { return remarks != null ? remarks : ""; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getJobTitle() { return jobTitle != null ? jobTitle : "Job #" + jobId; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getCompanyName() { return companyName != null ? companyName : "Company"; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public BigDecimal getSalaryPackage() { return salaryPackage != null ? salaryPackage : BigDecimal.ZERO; }
    public void setSalaryPackage(BigDecimal salaryPackage) { this.salaryPackage = salaryPackage; }

    public String getStudentName() { return studentName != null ? studentName : "Student #" + studentId; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail != null ? studentEmail : ""; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public BigDecimal getStudentCgpa() { return studentCgpa != null ? studentCgpa : BigDecimal.ZERO; }
    public void setStudentCgpa(BigDecimal studentCgpa) { this.studentCgpa = studentCgpa; }

    public String getStudentBranch() { return studentBranch != null ? studentBranch : "N/A"; }
    public void setStudentBranch(String studentBranch) { this.studentBranch = studentBranch; }

    public String getStudentRollNumber() { return studentRollNumber != null ? studentRollNumber : "N/A"; }
    public void setStudentRollNumber(String studentRollNumber) { this.studentRollNumber = studentRollNumber; }

    public String getAppliedDateFormatted() {
        return appliedDate != null ? appliedDate.toString().substring(0, Math.min(19, appliedDate.toString().length())) : "N/A";
    }

    public String getCgpaFormatted() {
        return studentCgpa != null ? studentCgpa.toPlainString() : "0.00";
    }

    @Override
    public String toString() {
        return getStudentName() + " -> " + getJobTitle() + " (" + getStatus() + ")";
    }
}
