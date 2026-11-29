package com.nexus.desktop;

import com.nexus.desktop.model.*;
import com.nexus.desktop.util.BinaryBackup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BinaryBackupTest {

    @TempDir
    Path tempDir;

    @Test
    public void testBackupSerializationAndDeserialization() throws IOException, ClassNotFoundException {
        JobDTO job = new JobDTO();
        job.setId(1);
        job.setTitle("Software Engineer");
        job.setSalaryPackage(new BigDecimal("15.00"));

        StudentDTO student = new StudentDTO();
        student.setId(10);
        student.setName("Alice Sharma");
        student.setCgpa(new BigDecimal("9.10"));

        CompanyDTO company = new CompanyDTO();
        company.setId(5);
        company.setName("Nexus Corp");

        ApplicationDTO app = new ApplicationDTO();
        app.setId(100);
        app.setStudentName("Alice Sharma");
        app.setStatus("SHORTLISTED");

        BackupSnapshot original = new BackupSnapshot(
                "Admin Placement",
                "Unit test backup snapshot",
                List.of(job),
                List.of(app),
                List.of(student),
                List.of(company)
        );

        assertNotNull(original.getChecksum());
        assertTrue(original.verifyIntegrity());

        File backupFile = tempDir.resolve("test_backup.nexus").toFile();
        BinaryBackup.createBackup(original, backupFile);

        assertTrue(backupFile.exists());
        assertTrue(backupFile.length() > 0);

        BackupSnapshot restored = BinaryBackup.readBackup(backupFile);
        assertNotNull(restored);
        assertEquals(original.getVersion(), restored.getVersion());
        assertEquals("Admin Placement", restored.getAdminUser());
        assertEquals(1, restored.getJobs().size());
        assertEquals(1, restored.getStudents().size());
        assertEquals(1, restored.getApplications().size());
        assertEquals(1, restored.getCompanies().size());
        assertEquals("Software Engineer", restored.getJobs().get(0).getTitle());
        assertEquals("Alice Sharma", restored.getStudents().get(0).getName());

        assertTrue(BinaryBackup.validateBackup(restored));
    }
}
