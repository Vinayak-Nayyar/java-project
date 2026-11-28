package com.nexus.placement.model;

/**
 * Model representing a real job listing from the naukri_jobs database.
 * Maps to the jobs table containing 30,000 imported market vacancies.
 */
public class NaukriJob {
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

    public NaukriJob() {
    }

    public NaukriJob(String uniqId, String crawlTimestamp, String jobTitle, String jobSalary,
                     String jobExperienceRequired, String keySkills, String roleCategory,
                     String location, String functionalArea, String industry, String role) {
        this.uniqId = uniqId;
        this.crawlTimestamp = crawlTimestamp;
        this.jobTitle = jobTitle;
        this.jobSalary = jobSalary;
        this.jobExperienceRequired = jobExperienceRequired;
        this.keySkills = keySkills;
        this.roleCategory = roleCategory;
        this.location = location;
        this.functionalArea = functionalArea;
        this.industry = industry;
        this.role = role;
    }

    public String getUniqId() {
        return uniqId;
    }

    public void setUniqId(String uniqId) {
        this.uniqId = uniqId;
    }

    public String getCrawlTimestamp() {
        return crawlTimestamp;
    }

    public void setCrawlTimestamp(String crawlTimestamp) {
        this.crawlTimestamp = crawlTimestamp;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getJobSalary() {
        return jobSalary;
    }

    public void setJobSalary(String jobSalary) {
        this.jobSalary = jobSalary;
    }

    public String getJobExperienceRequired() {
        return jobExperienceRequired;
    }

    public void setJobExperienceRequired(String jobExperienceRequired) {
        this.jobExperienceRequired = jobExperienceRequired;
    }

    public String getKeySkills() {
        return keySkills;
    }

    public void setKeySkills(String keySkills) {
        this.keySkills = keySkills;
    }

    public String getRoleCategory() {
        return roleCategory;
    }

    public void setRoleCategory(String roleCategory) {
        this.roleCategory = roleCategory;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getFunctionalArea() {
        return functionalArea;
    }

    public void setFunctionalArea(String functionalArea) {
        this.functionalArea = functionalArea;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "NaukriJob{" +
                "uniqId='" + uniqId + '\'' +
                ", jobTitle='" + jobTitle + '\'' +
                ", jobSalary='" + jobSalary + '\'' +
                ", location='" + location + '\'' +
                ", roleCategory='" + roleCategory + '\'' +
                '}';
    }
}
