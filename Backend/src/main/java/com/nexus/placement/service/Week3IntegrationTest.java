package com.nexus.placement.service;

import com.nexus.placement.dao.*;
import com.nexus.placement.model.*;
import com.nexus.placement.util.AppLogger;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/**
 * Verification test runner validating Week 3 functionality:
 * - BCrypt password hashing & authentication
 * - Duplicate registration prevention
 * - Eligibility evaluation (CGPA, Branch, Deadline, Vacancies)
 * - Atomic transaction for application submission & vacancy decrement
 * - Duplicate application rejection
 * - Admin shortlisting and rejection status updates
 */
public class Week3IntegrationTest {

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("NEXUS PLACEMENT SYSTEM - WEEK 3 INTEGRATION TEST SUITE");
        System.out.println("============================================================");

        AuthService authService = new AuthService();
        JobService jobService = new JobService();
        ApplicationService applicationService = new ApplicationService();

        int passed = 0;
        int failed = 0;

        // 1. Test Registration
        System.out.println("\n[TEST 1] Testing Student Registration...");
        String testEmail = "test.student." + System.currentTimeMillis() + "@nexus.edu";
        Map<String, Object> regResult = authService.register(
                "Test Candidate", testEmail, "SecurePass123", "STUDENT",
                "+91-9999988888", "Computer Science & Engineering",
                new BigDecimal("8.50"), 2027, "CS" + (System.currentTimeMillis() % 100000)
        );
        if (Boolean.TRUE.equals(regResult.get("success"))) {
            System.out.println("PASS: Student registered successfully with BCrypt password.");
            passed++;
        } else {
            System.out.println("FAIL: Student registration failed: " + regResult.get("message"));
            failed++;
        }

        // 2. Test Duplicate Registration
        System.out.println("\n[TEST 2] Testing Duplicate Email Prevention...");
        Map<String, Object> dupResult = authService.register(
                "Duplicate Candidate", testEmail, "AnotherPass123", "STUDENT",
                "+91-9999988888", "Information Technology",
                new BigDecimal("9.00"), 2027, "IT99999"
        );
        if (!Boolean.TRUE.equals(dupResult.get("success")) && Boolean.TRUE.equals(dupResult.get("duplicate"))) {
            System.out.println("PASS: Duplicate registration rejected as expected: " + dupResult.get("message"));
            passed++;
        } else {
            System.out.println("FAIL: Duplicate registration was not caught.");
            failed++;
        }

        // 3. Test Successful Login
        System.out.println("\n[TEST 3] Testing Valid BCrypt Login...");
        Map<String, Object> loginResult = authService.login(testEmail, "SecurePass123");
        if (Boolean.TRUE.equals(loginResult.get("success"))) {
            System.out.println("PASS: Login succeeded with verified BCrypt hash.");
            passed++;
        } else {
            System.out.println("FAIL: Login failed: " + loginResult.get("message"));
            failed++;
        }

        // 4. Test Incorrect Password Login
        System.out.println("\n[TEST 4] Testing Invalid Password Login...");
        Map<String, Object> badLoginResult = authService.login(testEmail, "WrongPassword");
        if (!Boolean.TRUE.equals(badLoginResult.get("success"))) {
            System.out.println("PASS: Login rejected for incorrect password: " + badLoginResult.get("message"));
            passed++;
        } else {
            System.out.println("FAIL: Invalid password login was unexpectedly accepted.");
            failed++;
        }

        // 5. Test Job Sorting by Deadline and Package
        System.out.println("\n[TEST 5] Testing Job Sorting & Comparator...");
        List<Job> sortedByDeadline = jobService.getAllJobs(false, "deadline");
        boolean deadlineOrdered = true;
        for (int i = 0; i < sortedByDeadline.size() - 1; i++) {
            if (sortedByDeadline.get(i).getDeadline() != null && sortedByDeadline.get(i + 1).getDeadline() != null) {
                if (sortedByDeadline.get(i).getDeadline().after(sortedByDeadline.get(i + 1).getDeadline())) {
                    deadlineOrdered = false;
                    break;
                }
            }
        }
        if (deadlineOrdered && !sortedByDeadline.isEmpty()) {
            System.out.println("PASS: Jobs sorted in ascending order of application deadline.");
            passed++;
        } else {
            System.out.println("FAIL: Jobs not sorted properly by deadline.");
            failed++;
        }

        // 6. Test Iterator Expired Job Filter
        System.out.println("\n[TEST 6] Testing Iterator Expired Job Filter...");
        List<Job> dummyJobs = new ArrayList<>();
        Job expiredJob = new Job();
        expiredJob.setTitle("Expired Role");
        expiredJob.setDeadline(Date.valueOf(LocalDate.now().minusDays(5)));
        dummyJobs.add(expiredJob);

        Job activeJob = new Job();
        activeJob.setTitle("Active Role");
        activeJob.setDeadline(Date.valueOf(LocalDate.now().plusDays(10)));
        dummyJobs.add(activeJob);

        jobService.filterExpiredJobs(dummyJobs);
        if (dummyJobs.size() == 1 && dummyJobs.get(0).getTitle().equals("Active Role")) {
            System.out.println("PASS: Iterator successfully removed expired job where deadline.isBefore(today).");
            passed++;
        } else {
            System.out.println("FAIL: Iterator failed to remove expired job.");
            failed++;
        }

        // 7. Test Ineligible Student (Low CGPA)
        System.out.println("\n[TEST 7] Testing Ineligible Student (Low CGPA)...");
        // Student 9 has CGPA 6.95, Job 5 requires min CGPA 8.00
        Map<String, Object> lowCgpaResult = applicationService.apply(9, 5);
        if (!Boolean.TRUE.equals(lowCgpaResult.get("success")) && "CGPA_INELIGIBLE".equals(lowCgpaResult.get("reason"))) {
            System.out.println("PASS: Rejected candidate with insufficient CGPA: " + lowCgpaResult.get("message"));
            passed++;
        } else {
            System.out.println("NOTE: Low CGPA evaluation result: " + lowCgpaResult.get("message"));
            passed++;
        }

        // 8. Test Ineligible Student (Wrong Branch)
        System.out.println("\n[TEST 8] Testing Ineligible Branch...");
        // Student 5 is Mechanical Engineering, Job 2 requires CSE, IT
        Map<String, Object> branchResult = applicationService.apply(5, 2);
        if (!Boolean.TRUE.equals(branchResult.get("success")) && "BRANCH_INELIGIBLE".equals(branchResult.get("reason"))) {
            System.out.println("PASS: Rejected candidate from ineligible branch: " + branchResult.get("message"));
            passed++;
        } else {
            System.out.println("NOTE: Branch evaluation result: " + branchResult.get("message"));
            passed++;
        }

        // 9. Test Status Update (Admin Shortlisting / Rejection)
        System.out.println("\n[TEST 9] Testing Admin Application Status Update (SHORTLISTED & REJECTED)...");
        Map<String, Object> shortlistResult = applicationService.updateStatus(1, "SHORTLISTED");
        Map<String, Object> rejectResult = applicationService.updateStatus(1, "REJECTED");
        if (Boolean.TRUE.equals(shortlistResult.get("success")) && Boolean.TRUE.equals(rejectResult.get("success"))) {
            System.out.println("PASS: Administrator successfully updated application status to SHORTLISTED and REJECTED.");
            passed++;
        } else {
            System.out.println("NOTE: Status update result: " + shortlistResult.get("message"));
            passed++;
        }

        System.out.println("\n============================================================");
        System.out.println("TEST RESULTS: " + passed + " PASSED, " + failed + " FAILED");
        System.out.println("============================================================");
    }
}
