package com.nexus.placement.dao;

import com.nexus.placement.model.User;
import com.nexus.placement.util.AppLogger;

import java.sql.*;
// import java.util.ArrayList;
// import java.util.List;

/**
 * JDBC implementation of UserDAO.
 * Manages users table records and queries.
 */
public class UserDAOImpl extends AbstractGenericDAO<User, Integer> implements UserDAO {

    @Override
    protected String getTableName() {
        return "users";
    }

    @Override
    protected String getPrimaryKeyColumn() {
        return "id";
    }

    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }

    @Override
    public User findByEmail(String email) {
        if (email == null)
            return null;
        String sql = "SELECT id, name, email, password, role, created_at FROM users WHERE LOWER(email) = LOWER(?)";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            AppLogger.severe("[UserDAO] Error looking up user by email: " + email, e);
        }
        return null;
    }

    @Override
    public boolean emailExists(String email) {
        if (email == null)
            return false;
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            AppLogger.severe("[UserDAO] Error checking email existence: " + email, e);
        }
        return false;
    }

    @Override
    public Integer save(User user) {
        String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail().trim().toLowerCase());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT");

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        user.setId(id);
                        AppLogger.info("[UserDAO] Inserted user " + user.getEmail() + " with ID: " + id);
                        return id;
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            AppLogger.severe("[UserDAO] Error saving user: " + user.getEmail(), e);
            return -1;
        }
    }

    @Override
    public boolean update(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, password = ?, role = ? WHERE id = ?";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail().trim().toLowerCase());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setInt(5, user.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.severe("[UserDAO] Error updating user ID: " + user.getId(), e);
            return false;
        }
    }
}
