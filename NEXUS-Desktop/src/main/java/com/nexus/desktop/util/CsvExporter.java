package com.nexus.desktop.util;

import com.nexus.desktop.model.ApplicationDTO;
import com.nexus.desktop.model.DashboardStatsDTO;
import com.nexus.desktop.model.JobDTO;
import com.nexus.desktop.model.StudentDTO;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Utility for exporting NEXUS records to RFC-4180 compliant CSV files with UTF-8 encoding.
 */
public class CsvExporter {

    public static void exportStudents(List<StudentDTO> students, File targetFile) throws IOException {
        ensureParentDirectory(targetFile);
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            // Write BOM for Excel UTF-8 compatibility
            writer.write('\ufeff');
            writer.write("Student ID,Roll Number,Full Name,Email,Branch,CGPA,Graduation Year,Phone,Status\n");
            for (StudentDTO s : students) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s,%d,%s,%s\n",
                        s.getId(),
                        escape(s.getRollNumber()),
                        escape(s.getName()),
                        escape(s.getEmail()),
                        escape(s.getBranch()),
                        escape(s.getCgpaFormatted()),
                        s.getGraduationYear(),
                        escape(s.getPhone()),
                        escape(s.getPlacementStatus())
                ));
            }
        }
    }

    public static void exportApplicants(List<ApplicationDTO> applicants, File targetFile) throws IOException {
        ensureParentDirectory(targetFile);
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            writer.write("Application ID,Student Name,Roll Number,Email,Branch,CGPA,Company,Job Title,Applied Date,Status,Remarks\n");
            for (ApplicationDTO a : applicants) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s\n",
                        a.getId(),
                        escape(a.getStudentName()),
                        escape(a.getStudentRollNumber()),
                        escape(a.getStudentEmail()),
                        escape(a.getStudentBranch()),
                        escape(a.getCgpaFormatted()),
                        escape(a.getCompanyName()),
                        escape(a.getJobTitle()),
                        escape(a.getAppliedDateFormatted()),
                        escape(a.getStatus()),
                        escape(a.getRemarks())
                ));
            }
        }
    }

    public static void exportJobs(List<JobDTO> jobs, File targetFile) throws IOException {
        ensureParentDirectory(targetFile);
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            writer.write("Job ID,Company,Designation,Category,Location,Package (LPA),Min CGPA,Eligible Branches,Vacancies,Deadline,Status\n");
            for (JobDTO j : jobs) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%d,%s,%s\n",
                        j.getId(),
                        escape(j.getCompanyName()),
                        escape(j.getTitle()),
                        escape(j.getJobType()),
                        escape(j.getLocation()),
                        escape(j.getPackageFormatted()),
                        escape(j.getMinCgpa().toPlainString()),
                        escape(j.getEligibleBranch()),
                        j.getVacancies(),
                        escape(j.getDeadlineFormatted()),
                        escape(j.getStatus())
                ));
            }
        }
    }

    public static void exportStatistics(DashboardStatsDTO stats, File targetFile) throws IOException {
        ensureParentDirectory(targetFile);
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            writer.write('\ufeff');
            writer.write("Metric,Value\n");
            writer.write("Total Registered Students," + stats.getTotalStudents() + "\n");
            writer.write("Active Placement Drives," + stats.getTotalJobs() + "\n");
            writer.write("Partner Companies," + stats.getTotalCompanies() + "\n");
            writer.write("Total Applications," + stats.getTotalApplications() + "\n");
            writer.write("Shortlisted Applicants," + stats.getShortlistedCount() + "\n");
            writer.write("Accepted Offers," + stats.getAcceptedOffers() + "\n");
            writer.write("Placement Rate (%)," + stats.getPlacementPercentage() + "%\n");
            writer.write("Average Package (LPA)," + stats.getAveragePackage() + " LPA\n");
        }
    }

    public static String escape(String field) {
        if (field == null) return "";
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }

    private static void ensureParentDirectory(File file) {
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
    }
}
