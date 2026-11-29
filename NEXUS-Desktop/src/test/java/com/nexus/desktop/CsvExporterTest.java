package com.nexus.desktop;

import com.nexus.desktop.model.ApplicationDTO;
import com.nexus.desktop.model.JobDTO;
import com.nexus.desktop.model.StudentDTO;
import com.nexus.desktop.util.CsvExporter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CsvExporterTest {

    @TempDir
    Path tempDir;

    @Test
    public void testCsvEscaping() {
        assertEquals("SimpleText", CsvExporter.escape("SimpleText"));
        assertEquals("\"Contains, Comma\"", CsvExporter.escape("Contains, Comma"));
        assertEquals("\"Quotes \"\"Inside\"\"\"", CsvExporter.escape("Quotes \"Inside\""));
        assertEquals("\"Line1\nLine2\"", CsvExporter.escape("Line1\nLine2"));
        assertEquals("", CsvExporter.escape(null));
    }

    @Test
    public void testExportStudents() throws IOException {
        StudentDTO s = new StudentDTO();
        s.setId(1);
        s.setName("Test Student, Jr.");
        s.setRollNumber("CS2026");
        s.setEmail("test@nexus.edu");
        s.setBranch("Computer Science");
        s.setCgpa(new BigDecimal("9.25"));
        s.setGraduationYear(2027);
        s.setPhone("+91-9999999999");
        s.setPlacementStatus("Shortlisted");

        File file = tempDir.resolve("students.csv").toFile();
        CsvExporter.exportStudents(List.of(s), file);

        assertTrue(file.exists());
        String content = Files.readString(file.toPath());
        assertTrue(content.contains("Student ID,Roll Number,Full Name"));
        assertTrue(content.contains("\"Test Student, Jr.\""));
        assertTrue(content.contains("9.25"));
    }

    @Test
    public void testExportJobs() throws IOException {
        JobDTO j = new JobDTO();
        j.setId(101);
        j.setCompanyName("Apex, Technologies");
        j.setTitle("Cloud Architect");
        j.setJobType("Full-time");
        j.setLocation("Bengaluru");
        j.setSalaryPackage(new BigDecimal("18.50"));
        j.setMinCgpa(new BigDecimal("8.0"));
        j.setEligibleBranch("CSE, IT");
        j.setVacancies(4);
        j.setDeadline(Date.valueOf("2026-12-31"));
        j.setStatus("ACTIVE");

        File file = tempDir.resolve("jobs.csv").toFile();
        CsvExporter.exportJobs(List.of(j), file);

        assertTrue(file.exists());
        String content = Files.readString(file.toPath());
        assertTrue(content.contains("Job ID,Company,Designation"));
        assertTrue(content.contains("\"Apex, Technologies\""));
        assertTrue(content.contains("18.50 LPA"));
    }
}
