package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CompanyDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String industry;
    private String location;
    private String website;
    private String contactEmail;
    private String description;

    public CompanyDTO() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name != null ? name : "Company #" + id; }
    public void setName(String name) { this.name = name; }

    public String getIndustry() { return industry != null ? industry : "General"; }
    public void setIndustry(String industry) { this.industry = industry; }

    public String getLocation() { return location != null ? location : "India"; }
    public void setLocation(String location) { this.location = location; }

    public String getWebsite() { return website != null ? website : ""; }
    public void setWebsite(String website) { this.website = website; }

    public String getContactEmail() { return contactEmail != null ? contactEmail : ""; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getDescription() { return description != null ? description : ""; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return getName();
    }
}
