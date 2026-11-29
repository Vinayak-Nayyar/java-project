package com.nexus.desktop;

import com.nexus.desktop.model.NaukriJob;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NaukriJobTest {

    @Test
    public void testCompanyNameFallback() {
        NaukriJob job1 = new NaukriJob();
        job1.setJobTitle("Cloud Architect");
        job1.setIndustry("IT-Software, Software Services");

        assertEquals("IT-Software", job1.getCompanyName());

        NaukriJob job2 = new NaukriJob();
        job2.setCompanyName("Apex Solutions");
        assertEquals("Apex Solutions", job2.getCompanyName());
    }

    @Test
    public void testJobAttributes() {
        NaukriJob job = new NaukriJob();
        job.setJobTitle("Full Stack Developer");
        job.setLocation("Bengaluru / Bangalore");
        job.setJobSalary("12,00,000 - 18,00,000 PA");

        assertTrue(job.toString().contains("Full Stack Developer"));
        assertTrue(job.toString().contains("Bengaluru"));
    }
}
