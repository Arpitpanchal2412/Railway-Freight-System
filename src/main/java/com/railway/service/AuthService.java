package com.railway.service;

import com.railway.dao.UserDAO;
import com.railway.model.User;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Authentication and User Security Service.
 * Implements BCrypt password hashing and credential validation.
 */
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Authenticates user against MySQL database using BCrypt hash comparison.
     *
     * @param username user login handle
     * @param rawPassword plain text password entered in login form
     * @return User object if authentication succeeds and account is active, null otherwise
     */
    public User authenticate(String username, String rawPassword) {
        if (username == null || rawPassword == null || username.trim().isEmpty() || rawPassword.trim().isEmpty()) {
            logger.warn("Authentication failed: empty username or password received.");
            return null;
        }

        User user = userDAO.findByUsername(username.trim());
        if (user == null) {
            logger.warn("Authentication failed: username '{}' not found.", username);
            return null;
        }

        if (!user.isActive()) {
            logger.warn("Authentication failed: user account '{}' is marked INACTIVE.", username);
            return null;
        }

        try {
            if (BCrypt.checkpw(rawPassword, user.getPasswordHash())) {
                logger.info("Authentication successful for user '{}' with role '{}'.", user.getUsername(), user.getRole());
                return user;
            } else {
                logger.warn("Authentication failed: incorrect password for user '{}'.", username);
            }
        } catch (Exception e) {
            logger.error("Error during BCrypt password verification for user '{}': {}", username, e.getMessage(), e);
        }

        return null;
    }

    /**
     * Hashes a plain text password with BCrypt and salt factor 10.
     *
     * @param rawPassword plain text password
     * @return 60-character BCrypt hash string
     */
    public String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    /**
     * Safely updates a user password verifying old password first.
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        User user = userDAO.findById(userId);
        if (user == null) return false;

        if (!BCrypt.checkpw(oldPassword, user.getPasswordHash())) {
            logger.warn("Password change rejected: old password mismatch for user ID {}", userId);
            return false;
        }

        String newHash = hashPassword(newPassword);
        return userDAO.updatePassword(userId, newHash);
    }
}
