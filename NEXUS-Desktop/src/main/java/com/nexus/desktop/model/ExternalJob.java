package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalJob implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String source;
    private String title;
    private String company;
    private String location;
    private String jobType;
    private String category;
    private String tags;
    private String salaryText;
    private String description;
    private String applyUrl;
    private String publishedAt;

    public ExternalJob() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSource() { return source != null ? source : "Board"; }
    public void setSource(String source) { this.source = source; }

    public String getTitle() { return title != null ? title : ""; }
    public void setTitle(String title) { this.title = title; }

    public String getCompany() { return company != null ? company : "Company"; }
    public void setCompany(String company) { this.company = company; }

    public String getLocation() { return location != null ? location : "Remote"; }
    public void setLocation(String location) { this.location = location; }

    public String getJobType() { return jobType != null ? jobType : "Full-time"; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public String getCategory() { return category != null ? category : "Software"; }
    public void setCategory(String category) { this.category = category; }

    public String getTags() { return tags != null ? tags : ""; }
    public void setTags(String tags) { this.tags = tags; }

    public String getSalaryText() { return salaryText != null ? salaryText : "Competitive"; }
    public void setSalaryText(String salaryText) { this.salaryText = salaryText; }

    public String getDescription() { return description != null ? description : ""; }
    public void setDescription(String description) { this.description = description; }

    public String getApplyUrl() { return applyUrl; }
    public void setApplyUrl(String applyUrl) { this.applyUrl = applyUrl; }

    public String getPublishedAt() { return publishedAt; }
    public void setPublishedAt(String publishedAt) { this.publishedAt = publishedAt; }
}
