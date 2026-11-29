package com.nexus.placement.ats;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AtsAnalyzerTest {

    static final String GOOD = """
            Vinayak Test
            test_be24@thapar.edu | +91 98765 43210 | linkedin.com/in/test | github.com/test

            EDUCATION
            B.E. Computer Science, Thapar Institute, CGPA 8.5, 2024-2028

            SKILLS
            Java, Spring Boot, MySQL, JDBC, React, TypeScript, Git, Docker, REST API, Python, Data Structures

            PROJECTS
            Placement Portal: Built a full-stack placement system with Spring Boot and React serving 500 students.
            Designed REST APIs and optimized SQL queries, reducing response time by 40%.
            Implemented BCrypt authentication and role based access. Deployed with Docker and automated tests with JUnit.
            Developed a vitals monitoring app with OpenCV and Python, improved accuracy by 12%.

            EXPERIENCE
            Software Intern, Acme Corp
            Led a team of 4 to deliver a dashboard used by 200 users. Migrated 30 endpoints to Spring Boot.
            Created CI/CD pipeline with GitHub Actions, cutting release time by 50%.
            Analyzed 10000 records with Pandas and presented results to management.

            ACHIEVEMENTS
            Won the college hackathon among 120 teams. Solved 400 problems on competitive platforms.
            Organized a workshop for 80 students on Git and Linux. Built several open source tools used by 300 developers.
            Collaborated with 3 teams and delivered a mobile app with Flutter and Firebase integration in 6 weeks.
            """;

    @Test
    void containsTermHandlesCAndCpp() {
        Set<String> s = AtsAnalyzer.extractSkills("Experienced in C++ and C# but also plain C programming");
        assertTrue(s.contains("C++"));
        assertTrue(s.contains("C#"));
        assertTrue(s.contains("C"));
        Set<String> onlyCpp = AtsAnalyzer.extractSkills("I know c++ only");
        assertTrue(onlyCpp.contains("C++"));
        assertFalse(onlyCpp.contains("C"));
        assertFalse(AtsAnalyzer.extractSkills("javascript developer").contains("Java"));
    }

    @Test
    void goodResumeScoresHighAgainstMatchingJob() {
        Map<String, Object> r = AtsAnalyzer.analyze(GOOD, List.of("Java", "Spring Boot", "MySQL", "React"), "Java Developer");
        int score = (Integer) r.get("score");
        assertTrue(score >= 75, "expected a strong score but was " + score);
        assertTrue(((List<?>) r.get("missingKeywords")).isEmpty());
        assertEquals(true, r.get("readable"));
    }

    @Test
    void missingKeywordsAreReportedAndLowerScore() {
        Map<String, Object> match = AtsAnalyzer.analyze(GOOD, List.of("Java", "Spring Boot"), "Java Developer");
        Map<String, Object> gap = AtsAnalyzer.analyze(GOOD, List.of("Kubernetes", "Kafka", "Angular", "Go"), "Platform Engineer");
        assertTrue((Integer) gap.get("score") < (Integer) match.get("score"));
        List<?> missing = (List<?>) gap.get("missingKeywords");
        assertTrue(missing.contains("Kafka"));
        assertTrue(((List<?>) gap.get("suggestions")).stream().anyMatch(x -> x.toString().contains("Missing keywords")));
    }

    @Test
    void emptyOrScannedPdfIsFlaggedUnreadable() {
        Map<String, Object> r = AtsAnalyzer.analyze("  ", List.of("Java"), null);
        assertEquals(false, r.get("readable"));
        assertEquals(0, r.get("score"));
    }

    @Test
    void scoreAlwaysWithinBoundsAndBreakdownSumsToScore() {
        Map<String, Object> r = AtsAnalyzer.analyze(GOOD, List.of(), null);
        int sum = 0;
        for (Object o : (List<?>) r.get("breakdown")) sum += (Integer) ((Map<?, ?>) o).get("points");
        assertEquals(sum, r.get("score"));
        assertTrue(sum >= 0 && sum <= 100);
    }

    @Test
    void sameInputGivesSameScore() {
        assertEquals(AtsAnalyzer.analyze(GOOD, List.of("Java"), "x").get("score"),
                AtsAnalyzer.analyze(GOOD, List.of("Java"), "x").get("score"));
    }
}
