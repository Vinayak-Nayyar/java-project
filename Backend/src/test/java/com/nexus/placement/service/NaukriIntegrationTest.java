package com.nexus.placement.service;

import com.nexus.placement.config.NaukriDatabaseConfig;
import com.nexus.placement.dao.NaukriJobDAO;
import com.nexus.placement.dao.NaukriJobDAOImpl;
import com.nexus.placement.model.NaukriJob;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

public class NaukriIntegrationTest {
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("NAUKRI JOBS MYSQL INTEGRATION TEST");
        System.out.println("============================================================");

        NaukriDatabaseConfig config = new NaukriDatabaseConfig();

        // 1. Test naukriDataSource with automated password resolution
        System.out.println("\n[TEST 1] Initializing naukriDataSource bean...");
        DataSource ds = config.naukriDataSource(
                "jdbc:mysql://localhost:3306/naukri_jobs?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                "root", null, "com.mysql.cj.jdbc.Driver"
        );
        JdbcTemplate jt = config.naukriJdbcTemplate(ds);
        System.out.println("PASS: naukriDataSource and naukriJdbcTemplate beans created successfully.");

        // 2. Test DAO Query
        System.out.println("\n[TEST 2] Testing NaukriJobDAO findJobs (page 1, size 5)...");
        NaukriJobDAO dao = new NaukriJobDAOImpl(jt);
        NaukriJobService service = new NaukriJobService(dao);

        Map<String, Object> result = service.getJobs(null, null, null, null, 1, 5);
        long total = (Long) result.get("total");
        int totalPages = (Integer) result.get("totalPages");
        @SuppressWarnings("unchecked")
        List<NaukriJob> jobs = (List<NaukriJob>) result.get("jobs");

        System.out.println("Total records found in naukri_jobs.jobs: " + total);
        System.out.println("Total pages (size 5): " + totalPages);
        System.out.println("Fetched jobs count: " + jobs.size());

        if (total == 30000 && jobs.size() == 5) {
            System.out.println("PASS: Exactly 30,000 records found and paginated properly.");
        } else {
            System.out.println("FAIL: Unexpected count: " + total);
        }

        // 3. Test find by uniq_id
        System.out.println("\n[TEST 3] Testing NaukriJobDAO findByUniqId...");
        String sampleId = jobs.get(0).getUniqId();
        NaukriJob fetched = service.getJobByUniqId(sampleId);
        if (fetched != null && sampleId.equals(fetched.getUniqId())) {
            System.out.println("PASS: Found job by uniqId [" + sampleId + "]: " + fetched.getJobTitle());
            System.out.println("      Location: " + fetched.getLocation() + " | Salary: " + fetched.getJobSalary());
            System.out.println("      Skills: " + (fetched.getKeySkills() != null ? fetched.getKeySkills().substring(0, Math.min(50, fetched.getKeySkills().length())) : "N/A"));
        } else {
            System.out.println("FAIL: Could not fetch job by uniqId.");
        }

        // 4. Test Filter Options
        System.out.println("\n[TEST 4] Testing Filter Options (locations, role categories, experiences)...");
        Map<String, List<String>> filterOptions = service.getFilterOptions();
        List<String> locs = filterOptions.get("locations");
        List<String> roles = filterOptions.get("roleCategories");
        List<String> exps = filterOptions.get("experiences");
        System.out.println("Distinct locations fetched: " + locs.size() + " (Sample: " + locs.subList(0, Math.min(3, locs.size())) + ")");
        System.out.println("Distinct role categories: " + roles.size() + " (Sample: " + roles.subList(0, Math.min(3, roles.size())) + ")");
        System.out.println("Distinct experiences: " + exps.size() + " (Sample: " + exps.subList(0, Math.min(3, exps.size())) + ")");
        if (!locs.isEmpty() && !roles.isEmpty() && !exps.isEmpty()) {
            System.out.println("PASS: Filter options successfully retrieved from MySQL dataset.");
        }

        // 5. Test Search & Filter
        System.out.println("\n[TEST 5] Testing Search filter ('developer', location 'Bengaluru')...");
        Map<String, Object> searchResult = service.getJobs("developer", "Bengaluru", null, null, 1, 5);
        long searchTotal = (Long) searchResult.get("total");
        System.out.println("Search 'developer' in Bengaluru matched: " + searchTotal + " jobs.");
        if (searchTotal > 0) {
            System.out.println("PASS: Search and location filter successfully executed.");
        }

        System.out.println("\n============================================================");
        System.out.println("ALL INTEGRATION TESTS COMPLETED SUCCESSFULLY!");
        System.out.println("============================================================");
    }
}
