package com.nexus.placement.extjobs;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExternalJobParsingTest {

    private static final ObjectMapper M = new ObjectMapper();

    @Test
    void remotiveJobsAreParsedAndHtmlIsStripped() throws Exception {
        String json = """
            {"jobs":[
              {"id":2091212,"url":"https://remotive.com/remote-jobs/software-dev/java-dev-1","title":"Java Developer",
               "company_name":"Acme ","category":"Software Development","tags":["java","spring"],
               "job_type":"full_time","publication_date":"2026-11-25T11:26:35",
               "candidate_required_location":"Worldwide","salary":"",
               "description":"<p>Build <b>APIs</b></p><script>alert(1)</script><ul><li>Java</li></ul>"},
              {"id":2,"url":"javascript:alert(1)","title":"Bad link job"},
              {"id":3,"url":"https://remotive.com/x","title":""}
            ]}""";
        List<ExternalJob> jobs = RemotiveProvider.parse(M.readTree(json));
        assertEquals(1, jobs.size());
        ExternalJob j = jobs.get(0);
        assertEquals("remotive", j.source());
        assertEquals("2091212", j.sourceJobId());
        assertEquals("java, spring", j.tags());
        assertNull(j.salaryText());
        assertFalse(j.description().contains("<"));
        assertFalse(j.description().contains("alert"));
        assertTrue(j.description().contains("Build APIs") || j.description().contains("Build  APIs"));
        assertNotNull(j.publishedAt());
        assertTrue(j.applyUrl().startsWith("https://remotive.com/"));
    }

    @Test
    void adzunaJobsAreParsed() throws Exception {
        String json = """
            {"results":[{"id":"4471","title":"<strong>Data</strong> Analyst","redirect_url":"https://www.adzuna.in/land/ad/4471",
              "created":"2026-11-27T08:00:00Z","company":{"display_name":"Foo Ltd"},
              "location":{"display_name":"Pune, Maharashtra"},"salary_min":600000,"salary_max":900000,
              "category":{"label":"IT Jobs"},"description":"SQL and Excel"}]}""";
        List<ExternalJob> jobs = AdzunaProvider.parse(M.readTree(json));
        assertEquals(1, jobs.size());
        assertEquals("Data Analyst", jobs.get(0).title());
        assertEquals("Pune, Maharashtra", jobs.get(0).location());
        assertTrue(jobs.get(0).salaryText().contains("600000"));
    }

    @Test
    void adzunaIsDisabledWithoutKeys() {
        // The test environment has no Adzuna keys, so the provider must stay off.
        if (System.getenv("ADZUNA_APP_ID") == null) assertFalse(new AdzunaProvider().isEnabled());
    }
}
