package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class JobDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int companyId;
    private String companyName;
    private String title;
    private String description;
    private String jobType;
    private BigDecimal salaryPackage;
    private String eligibleBranch;
    private BigDecimal minCgpa;
    private String location;
    private int vacancies;
    private Date deadline;
    private String status;
    private int applicantCount;

    public JobDTO() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName != null ? companyName : "Company #" + companyId; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getJobType() { return jobType != null ? jobType : "Full-time"; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public BigDecimal getSalaryPackage() { return salaryPackage != null ? salaryPackage : BigDecimal.ZERO; }
    public void setSalaryPackage(BigDecimal salaryPackage) { this.salaryPackage = salaryPackage; }

    public String getEligibleBranch() { return eligibleBranch != null ? eligibleBranch : "ALL"; }
    public void setEligibleBranch(String eligibleBranch) { this.eligibleBranch = eligibleBranch; }

    public BigDecimal getMinCgpa() { return minCgpa != null ? minCgpa : BigDecimal.ZERO; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }

    public String getLocation() { return location != null ? location : "Not specified"; }
    public void setLocation(String location) { this.location = location; }

    public int getVacancies() { return vacancies; }
    public void setVacancies(int vacancies) { this.vacancies = vacancies; }

    public Date getDeadline() { return deadline; }
    public void setDeadline(Date deadline) { this.deadline = deadline; }

    public String getStatus() { return status != null ? status : "ACTIVE"; }
    public void setStatus(String status) { this.status = status; }

    public int getApplicantCount() { return applicantCount; }
    public void setApplicantCount(int applicantCount) { this.applicantCount = applicantCount; }

    public String getPackageFormatted() {
        return salaryPackage != null ? salaryPackage.toPlainString() + " LPA" : "N/A";
    }

    public String getDeadlineFormatted() {
        return deadline != null ? deadline.toString() : "Open";
    }

    @Override
    public String toString() {
        return title + " (" + getCompanyName() + ")";
    }
}
