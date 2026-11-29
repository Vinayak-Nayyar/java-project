package com.nexus.desktop;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.desktop.model.ApplicationDTO;
import com.nexus.desktop.model.DashboardStatsDTO;
import com.nexus.desktop.model.JobDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class ModelMappingTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    public void testJobDtoJsonDeserialization() throws Exception {
        String json = "{\"id\":42,\"title\":\"Cloud Developer\",\"companyName\":\"Apex Cloud\",\"salaryPackage\":16.5,\"vacancies\":3,\"status\":\"ACTIVE\"}";
        JobDTO dto = mapper.readValue(json, JobDTO.class);

        assertEquals(42, dto.getId());
        assertEquals("Cloud Developer", dto.getTitle());
        assertEquals("Apex Cloud", dto.getCompanyName());
        assertEquals(new BigDecimal("16.5"), dto.getSalaryPackage());
        assertEquals("16.5 LPA", dto.getPackageFormatted());
        assertEquals(3, dto.getVacancies());
    }

    @Test
    public void testDashboardStatsCalculations() {
        DashboardStatsDTO stats = new DashboardStatsDTO();
        stats.setTotalStudents(100);
        stats.setTotalApplications(150);
        stats.setShortlistedCount(40);
        stats.setAcceptedOffers(75);

        assertEquals(75.0, stats.getPlacementPercentage());
        assertEquals(35, stats.getPendingApplications()); // 150 - (40 + 75)
    }

    @Test
    public void testApplicationDtoDefaults() {
        ApplicationDTO app = new ApplicationDTO();
        assertEquals("APPLIED", app.getStatus());
        assertEquals("0.00", app.getCgpaFormatted());
        assertEquals("Job #0", app.getJobTitle());
    }
}
