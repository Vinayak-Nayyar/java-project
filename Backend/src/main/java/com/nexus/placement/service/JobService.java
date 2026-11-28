
package com.nexus.placement.service;

import com.nexus.placement.dao.JobDAO;
import com.nexus.placement.dao.JobDAOImpl;
import com.nexus.placement.dao.StudentDAO;
import com.nexus.placement.dao.StudentDAOImpl;
import com.nexus.placement.model.Job;
import com.nexus.placement.model.Student;
import com.nexus.placement.util.AppLogger;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Service
public class JobService {

    private final JobDAO jobDAO = new JobDAOImpl();
    private final StudentDAO studentDAO = new StudentDAOImpl();

    /**
     * Retrieves all jobs, optionally filtering expired jobs
     * and sorting by deadline or salary package.
     */
    public List<Job> getAllJobs(boolean filterExpired, String sortBy) {

        List<Job> jobs = jobDAO.findAll();

        if (jobs == null) {
            return new ArrayList<>();
        }

        if (filterExpired) {
            filterExpiredJobs(jobs);
        }

        sortJobs(jobs, sortBy);

        return jobs;
    }

    /**
     * Sorts jobs using null-safe Comparator implementations.
     */
    private void sortJobs(List<Job> jobs, String sortBy) {

        if (jobs == null || sortBy == null) {
            return;
        }

        if ("deadline".equalsIgnoreCase(sortBy)) {

            Comparator<Date> deadlineComparator = Comparator.nullsLast(Comparator.<Date>naturalOrder());

            jobs.sort((job1, job2) -> deadlineComparator.compare(
                    job1 == null ? null : job1.getDeadline(),
                    job2 == null ? null : job2.getDeadline()));

        } else if ("package".equalsIgnoreCase(sortBy)
                || "salary".equalsIgnoreCase(sortBy)) {

            Comparator<BigDecimal> salaryComparator = Comparator.nullsLast(Comparator.<BigDecimal>reverseOrder());

            jobs.sort((job1, job2) -> salaryComparator.compare(
                    job1 == null ? null : job1.getSalaryPackage(),
                    job2 == null ? null : job2.getSalaryPackage()));
        }
    }

    /**
     * Removes expired jobs using Iterator.
     * Expired condition: deadline.isBefore(LocalDate.now())
     */
    public void filterExpiredJobs(List<Job> jobs) {

        if (jobs == null) {
            return;
        }

        LocalDate today = LocalDate.now();

        Iterator<Job> iterator = jobs.iterator();

        while (iterator.hasNext()) {

            Job job = iterator.next();

            if (job == null) {
                iterator.remove();
                continue;
            }

            if (job.getDeadline() != null) {

                LocalDate deadline = job.getDeadline().toLocalDate();

                if (deadline.isBefore(today)) {
                    iterator.remove();
                }
            }
        }
    }

    /**
     * Filters jobs by search query, branch and category.
     */
    public List<Job> getJobsByFilters(
            String search,
            String branch,
            String category,
            String sortBy) {

        List<Job> jobs;

        if ((search != null && !search.trim().isEmpty())
                || (branch != null && !branch.trim().isEmpty()
                        && !branch.equalsIgnoreCase("ALL"))
                || (category != null && !category.trim().isEmpty())) {

            jobs = jobDAO.findByFilters(search, branch, category);

        } else {

            jobs = jobDAO.findAll();
        }

        if (jobs == null) {
            return new ArrayList<>();
        }

        sortJobs(jobs, sortBy);

        return jobs;
    }

    /**
     * Retrieves a job using its ID.
     */
    public Job getJobById(int id) {
        return jobDAO.findById(id);
    }

    /**
     * Retrieves jobs posted by a company.
     */
    public List<Job> getJobsByCompany(int companyId) {
        return jobDAO.findByCompanyId(companyId);
    }

    /**
     * Creates a new job.
     */
    public int createJob(Job job) {

        if (job == null) {
            throw new IllegalArgumentException("Job cannot be null.");
        }

        if (job.getVacancies() <= 0) {
            job.setVacancies(1);
        }

        return jobDAO.save(job);
    }

    /**
     * Updates an existing job.
     */
    public boolean updateJob(int id, Job job) {

        if (job == null) {
            throw new IllegalArgumentException("Job cannot be null.");
        }

        job.setId(id);

        return jobDAO.update(job);
    }

    /**
     * Deletes a job.
     */
    public boolean deleteJob(int id) {
        return jobDAO.delete(id);
    }

    /**
     * Finds jobs eligible for a particular student.
     *
     * Conditions:
     * 1. Student must exist.
     * 2. Vacancies must be available.
     * 3. Deadline must not have passed.
     * 4. Student must satisfy minimum CGPA.
     * 5. Student's branch must be eligible.
     */
    public List<Job> getEligibleJobsForStudent(int studentId) {

        Student student = studentDAO.findById(studentId);

        if (student == null) {
            student = studentDAO.findByUserId(studentId);
        }

        if (student == null) {

            AppLogger.warning(
                    "[JobService] Student not found with ID: " + studentId);

            return Collections.emptyList();
        }

        List<Job> allJobs = jobDAO.findAll();

        if (allJobs == null) {
            return Collections.emptyList();
        }

        filterExpiredJobs(allJobs);

        List<Job> eligibleJobs = new ArrayList<>();

        LocalDate today = LocalDate.now();

        for (Job job : allJobs) {

            if (job == null) {
                continue;
            }

            // 1. Check available vacancies
            if (job.getVacancies() <= 0) {
                continue;
            }

            // 2. Check application deadline
            if (job.getDeadline() != null
                    && job.getDeadline().toLocalDate().isBefore(today)) {
                continue;
            }

            // 3. Check minimum CGPA
            BigDecimal minCgpa = job.getMinCgpa();
            BigDecimal studentCgpa = student.getCgpa();

            if (minCgpa != null) {

                if (studentCgpa == null) {
                    continue;
                }

                if (studentCgpa.compareTo(minCgpa) < 0) {
                    continue;
                }
            }

            // 4. Check eligible branch
            if (!isBranchEligible(
                    student.getBranch(),
                    job.getEligibleBranch())) {
                continue;
            }

            eligibleJobs.add(job);
        }

        AppLogger.info(
                "[JobService] Found " + eligibleJobs.size()
                        + " eligible jobs for student ID " + studentId);

        return eligibleJobs;
    }

    /**
     * Checks whether a student's branch is eligible for a job.
     */
    public boolean isBranchEligible(
            String studentBranch,
            String eligibleBranch) {

        if (eligibleBranch == null
                || eligibleBranch.trim().isEmpty()
                || eligibleBranch.equalsIgnoreCase("All Branches")
                || eligibleBranch.equalsIgnoreCase("ALL")) {

            return true;
        }

        if (studentBranch == null || studentBranch.trim().isEmpty()) {
            return false;
        }

        String sBranch = studentBranch.toLowerCase().trim();
        String eBranch = eligibleBranch.toLowerCase().trim();

        // Exact or partial matching
        if (eBranch.contains(sBranch) || sBranch.contains(eBranch)) {
            return true;
        }

        // Computer Science
        if (sBranch.contains("computer") || sBranch.contains("cse")) {
            if (eBranch.contains("cse") || eBranch.contains("computer")) {
                return true;
            }
        }

        // Information Technology
        if (sBranch.contains("information") || sBranch.contains("it")) {
            if (eBranch.contains("it") || eBranch.contains("information")) {
                return true;
            }
        }

        // Electronics and Communication
        if (sBranch.contains("electronics")
                || sBranch.contains("communication")
                || sBranch.contains("ece")) {

            if (eBranch.contains("ece") || eBranch.contains("electronics")) {
                return true;
            }
        }

        // Electrical
        if (sBranch.contains("electrical") || sBranch.contains("eee")) {
            if (eBranch.contains("eee") || eBranch.contains("electrical")) {
                return true;
            }
        }

        // Mechanical
        if (sBranch.contains("mechanical") || sBranch.contains("mech")) {
            if (eBranch.contains("mech") || eBranch.contains("mechanical")) {
                return true;
            }
        }

        return false;
    }
}
