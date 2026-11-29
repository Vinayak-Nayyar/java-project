package com.nexus.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DashboardStatsDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private long totalStudents;
    private long totalCompanies;
    private long totalJobs;
    private long totalApplications;
    private long shortlistedCount;
    private long acceptedOffers;
    private Double averagePackage;
    private List<Map<String, Object>> recentCompanies = new ArrayList<>();
    private List<Map<String, Object>> recentApplications = new ArrayList<>();

    public DashboardStatsDTO() {}

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }

    public long getTotalJobs() { return totalJobs; }
    public void setTotalJobs(long totalJobs) { this.totalJobs = totalJobs; }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public long getShortlistedCount() { return shortlistedCount; }
    public void setShortlistedCount(long shortlistedCount) { this.shortlistedCount = shortlistedCount; }

    public long getAcceptedOffers() { return acceptedOffers; }
    public void setAcceptedOffers(long acceptedOffers) { this.acceptedOffers = acceptedOffers; }

    public Double getAveragePackage() { return averagePackage != null ? averagePackage : 0.0; }
    public void setAveragePackage(Double averagePackage) { this.averagePackage = averagePackage; }

    public List<Map<String, Object>> getRecentCompanies() { return recentCompanies; }
    public void setRecentCompanies(List<Map<String, Object>> recentCompanies) { this.recentCompanies = recentCompanies; }

    public List<Map<String, Object>> getRecentApplications() { return recentApplications; }
    public void setRecentApplications(List<Map<String, Object>> recentApplications) { this.recentApplications = recentApplications; }

    public double getPlacementPercentage() {
        if (totalStudents == 0) return 0.0;
        return Math.min(100.0, Math.round(((double) acceptedOffers / totalStudents) * 10000.0) / 100.0);
    }

    public long getPendingApplications() {
        long resolved = shortlistedCount + acceptedOffers;
        return Math.max(0, totalApplications - resolved);
    }
}
