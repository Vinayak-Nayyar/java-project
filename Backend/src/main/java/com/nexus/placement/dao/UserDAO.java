package com.nexus.placement.dao;

import com.nexus.placement.model.User;

/**
 * Data Access Object interface for User authentication and account management.
 */
public interface UserDAO extends GenericDAO<User, Integer> {

    /**
     * Finds a user record by email address.
     *
     * @param email unique email address
     * @return User object or null if not found
     */
    User findByEmail(String email);

    /**
     * Checks if a user already exists with the given email.
     *
     * @param email email to check
     * @return true if email exists, false otherwise
     */
    boolean emailExists(String email);
}
