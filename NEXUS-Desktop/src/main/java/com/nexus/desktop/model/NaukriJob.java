package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NaukriJob implements Serializable {
    private static final long serialVersionUID = 1L;

    private String uniqId;
    private String crawlTimestamp;
    private String jobTitle;
    private String jobSalary;
    private String jobExperienceRequired;
    private String keySkills;
    private String roleCategory;
    private String location;
    private String functionalArea;
    private String industry;
    private String role;
    private String companyName;

    public NaukriJob() {}

    public String getUniqId() { return uniqId; }
    public void setUniqId(String uniqId) { this.uniqId = uniqId; }

    public String getCrawlTimestamp() { return crawlTimestamp; }
    public void setCrawlTimestamp(String crawlTimestamp) { this.crawlTimestamp = crawlTimestamp; }

    public String getJobTitle() { return jobTitle != null ? jobTitle : "Software Opening"; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getJobSalary() { return jobSalary != null ? jobSalary : "Not Disclosed"; }
    public void setJobSalary(String jobSalary) { this.jobSalary = jobSalary; }

    public String getJobExperienceRequired() {
        return jobExperienceRequired != null ? jobExperienceRequired : "Fresher / 0-2 yrs";
    }
    public void setJobExperienceRequired(String jobExperienceRequired) {
        this.jobExperienceRequired = jobExperienceRequired;
    }

    public String getKeySkills() { return keySkills != null ? keySkills : "Java, SQL"; }
    public void setKeySkills(String keySkills) { this.keySkills = keySkills; }

    public String getRoleCategory() { return roleCategory != null ? roleCategory : "Software Development"; }
    public void setRoleCategory(String roleCategory) { this.roleCategory = roleCategory; }

    public String getLocation() { return location != null ? location : "Pan India"; }
    public void setLocation(String location) { this.location = location; }

    public String getFunctionalArea() { return functionalArea; }
    public void setFunctionalArea(String functionalArea) { this.functionalArea = functionalArea; }

    public String getIndustry() { return industry != null ? industry : "IT Services"; }
    public void setIndustry(String industry) { this.industry = industry; }

    public String getRole() { return role != null ? role : jobTitle; }
    public void setRole(String role) { this.role = role; }

    public String getCompanyName() {
        if (companyName != null && !companyName.trim().isEmpty()) return companyName;
        // Derive company name safely from industry or role category
        if (industry != null && industry.length() > 3) {
            String c = industry.split(",")[0].trim();
            if (c.length() < 35) return c;
        }
        return "National Tech Partner";
    }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    @Override
    public String toString() {
        return getJobTitle() + " - " + getLocation() + " (" + getJobSalary() + ")";
    }
}
