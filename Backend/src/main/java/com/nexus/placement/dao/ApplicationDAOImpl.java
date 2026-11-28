package com.nexus.placement.dao;

import com.nexus.placement.model.Application;
import com.nexus.placement.util.AppLogger;
import com.nexus.placement.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of ApplicationDAO.
 * Handles application lifecycle, student job status tracking, and transactional vacancy management.
 */
public class ApplicationDAOImpl extends AbstractGenericDAO<Application, Integer> implements ApplicationDAO {

    @Override
    protected String getTableName() {
        return "applications";
    }

    @Override
    protected String getPrimaryKeyColumn() {
        return "id";
    }

    @Override
    protected Application mapRow(ResultSet rs) throws SQLException {
        Application app = new Application();
        app.setId(rs.getInt("id"));
        app.setStudentId(rs.getInt("student_id"));
        app.setJobId(rs.getInt("job_id"));
        app.setAppliedDate(rs.getTimestamp("applied_date"));
        app.setStatus(rs.getString("status"));
        app.setRemarks(rs.getString("remarks"));

        // Optional joined fields
        try {
            app.setJobTitle(rs.getString("job_title"));
        } catch (SQLException ignored) {}
        try {
            app.setCompanyName(rs.getString("company_name"));
        } catch (SQLException ignored) {}
        try {
            app.setSalaryPackage(rs.getBigDecimal("salary_package"));
        } catch (SQLException ignored) {}
        try {
            app.setStudentName(rs.getString("student_name"));
        } catch (SQLException ignored) {}
        try {
            app.setStudentEmail(rs.getString("student_email"));
        } catch (SQLException ignored) {}
        try {
            app.setStudentRollNumber(rs.getString("student_roll_number"));
        } catch (SQLException ignored) {}
        try {
            app.setStudentBranch(rs.getString("student_branch"));
        } catch (SQLException ignored) {}
        try {
            app.setStudentCgpa(rs.getBigDecimal("student_cgpa"));
        } catch (SQLException ignored) {}

        return app;
    }

    @Override
    public List<Application> findByStudentId(int studentId) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.id, a.student_id, a.job_id, a.applied_date, a.status, a.remarks, " +
                     "j.title AS job_title, c.name AS company_name, j.salary_package " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "JOIN companies c ON j.company_id = c.id " +
                     "WHERE a.student_id = ? " +
                     "ORDER BY a.applied_date DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            AppLogger.info("[ApplicationDAO] Retrieved " + list.size() + " applications for student ID: " + studentId);
        } catch (SQLException e) {
            AppLogger.severe("[ApplicationDAO] Error in findByStudentId(" + studentId + ")", e);
        }
        return list;
    }

    @Override
    public List<Application> findByJobId(int jobId) {
        List<Application> list = new ArrayList<>();
        String sql = "SELECT a.id, a.student_id, a.job_id, a.applied_date, a.status, a.remarks, " +
                     "j.title AS job_title, c.name AS company_name, j.salary_package, " +
                     "u.name AS student_name, u.email AS student_email, s.roll_number AS student_roll_number, " +
                     "s.branch AS student_branch, s.cgpa AS student_cgpa " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "JOIN companies c ON j.company_id = c.id " +
                     "JOIN students s ON a.student_id = s.id " +
                     "JOIN users u ON s.user_id = u.id " +
                     "WHERE a.job_id = ? " +
                     "ORDER BY a.applied_date ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            AppLogger.info("[ApplicationDAO] Retrieved " + list.size() + " applicants for job ID: " + jobId);
        } catch (SQLException e) {
            AppLogger.severe("[ApplicationDAO] Error in findByJobId(" + jobId + ")", e);
        }
        return list;
    }

    @Override
    public boolean existsByStudentAndJob(int studentId, int jobId) {
        String sql = "SELECT 1 FROM applications WHERE student_id = ? AND job_id = ? LIMIT 1";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            AppLogger.severe("[ApplicationDAO] Error checking duplicate application (student: " + studentId + ", job: " + jobId + ")", e);
        }
        return false;
    }

    @Override
    public boolean updateStatus(int applicationId, String status) {
        String sql = "UPDATE applications SET status = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.toUpperCase().trim());
            ps.setInt(2, applicationId);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                AppLogger.info("[ApplicationDAO] Updated application ID " + applicationId + " status to " + status);
                return true;
            }
        } catch (SQLException e) {
            AppLogger.severe("[ApplicationDAO] Error updating status for application ID: " + applicationId, e);
        }
        return false;
    }

    @Override
    public boolean applyWithTransaction(int studentId, int jobId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin ACID Transaction

            // Step 1: Verify vacancy availability and lock job row
            int currentVacancies = -1;
            String checkJobSql = "SELECT vacancies FROM jobs WHERE id = ? FOR UPDATE";
            try (PreparedStatement psCheck = conn.prepareStatement(checkJobSql)) {
                psCheck.setInt(1, jobId);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        currentVacancies = rs.getInt("vacancies");
                    } else {
                        AppLogger.warning("[ApplicationDAO] Job not found with ID: " + jobId);
                        conn.rollback();
                        return false;
                    }
                }
            }

            if (currentVacancies <= 0) {
                AppLogger.warning("[ApplicationDAO] Zero vacancies available for job ID: " + jobId);
                conn.rollback();
                return false;
            }

            // Step 2: Insert application record
            String insertAppSql = "INSERT INTO applications (student_id, job_id, status) VALUES (?, ?, 'APPLIED')";
            try (PreparedStatement psInsert = conn.prepareStatement(insertAppSql)) {
                psInsert.setInt(1, studentId);
                psInsert.setInt(2, jobId);
                int inserted = psInsert.executeUpdate();
                if (inserted != 1) {
                    AppLogger.warning("[ApplicationDAO] Failed to insert application record.");
                    conn.rollback();
                    return false;
                }
            }

            // Step 3: Decrement job vacancy count
            String updateVacSql = "UPDATE jobs SET vacancies = vacancies - 1 WHERE id = ? AND vacancies > 0";
            try (PreparedStatement psUpdate = conn.prepareStatement(updateVacSql)) {
                psUpdate.setInt(1, jobId);
                int updated = psUpdate.executeUpdate();
                if (updated != 1) {
                    AppLogger.warning("[ApplicationDAO] Failed to decrement vacancies.");
                    conn.rollback();
                    return false;
                }
            }

            // Commit transaction
            conn.commit();
            AppLogger.info("[ApplicationDAO] Transaction successful: Student " + studentId + " applied for Job " + jobId + ". Vacancies remaining: " + (currentVacancies - 1));
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    AppLogger.severe("[ApplicationDAO] Transaction rolled back due to error: " + e.getMessage(), e);
                } catch (SQLException ex) {
                    AppLogger.severe("[ApplicationDAO] Error during transaction rollback", ex);
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Restore default auto-commit
                    conn.close();
                } catch (SQLException e) {
                    AppLogger.severe("[ApplicationDAO] Error resetting auto-commit or closing connection", e);
                }
            }
        }
    }

    @Override
    public Integer save(Application app) {
        String sql = "INSERT INTO applications (student_id, job_id, status, remarks) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, app.getStudentId());
            ps.setInt(2, app.getJobId());
            ps.setString(3, app.getStatus() != null ? app.getStatus() : "APPLIED");
            ps.setString(4, app.getRemarks());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        app.setId(id);
                        return id;
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            AppLogger.severe("[ApplicationDAO] Error saving application", e);
            return -1;
        }
    }

    @Override
    public boolean update(Application app) {
        String sql = "UPDATE applications SET status = ?, remarks = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, app.getStatus());
            ps.setString(2, app.getRemarks());
            ps.setInt(3, app.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.severe("[ApplicationDAO] Error updating application ID: " + app.getId(), e);
            return false;
        }
    }
}
