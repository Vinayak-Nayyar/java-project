package com.nexus.placement.dao;

import com.nexus.placement.model.Application;
import java.util.List;

/**
 * Data Access Object interface for Application entity operations.
 */
public interface ApplicationDAO extends GenericDAO<Application, Integer> {

    /**
     * Finds applications submitted by a specific student with joined job & company details.
     *
     * @param studentId ID from students table
     * @return List of Applications
     */
    List<Application> findByStudentId(int studentId);

    /**
     * Finds applicants for a specific job with joined student & user details.
     *
     * @param jobId ID of the job
     * @return List of Applications
     */
    List<Application> findByJobId(int jobId);

    /**
     * Checks if a student has already applied for a specific job.
     *
     * @param studentId student ID
     * @param jobId     job ID
     * @return true if an application already exists
     */
    boolean existsByStudentAndJob(int studentId, int jobId);

    /**
     * Updates the status of an application (e.g. SHORTLISTED, REJECTED).
     *
     * @param applicationId application primary key
     * @param status        new status
     * @return true if updated
     */
    boolean updateStatus(int applicationId, String status);

    /**
     * Transactionally inserts an application and decrements the job's available vacancies.
     *
     * @param studentId student applying
     * @param jobId     job being applied to
     * @return true if transaction succeeded and committed, false otherwise
     */
    boolean applyWithTransaction(int studentId, int jobId);
}
