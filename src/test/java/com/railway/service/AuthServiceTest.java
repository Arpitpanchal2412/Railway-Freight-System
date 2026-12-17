package com.railway.service;

import com.railway.model.User;
import com.railway.util.DBConnectionUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Authentication Service & BCrypt Security Test")
class AuthServiceTest {

    private static AuthService authService;

    @BeforeAll
    static void setUp() {
        authService = new AuthService();
    }

    @Test
    @DisplayName("Should authenticate admin user with valid password")
    void testAdminAuthenticationSuccess() {
        User user = authService.authenticate("admin", "admin123");
        assertNotNull(user, "Admin user should successfully authenticate");
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isAdmin());
    }

    @Test
    @DisplayName("Should authenticate operator user with valid password")
    void testOperatorAuthenticationSuccess() {
        User user = authService.authenticate("operator1", "operator123");
        assertNotNull(user, "Operator user should successfully authenticate");
        assertEquals("operator1", user.getUsername());
        assertEquals("OPERATOR", user.getRole());
        assertTrue(user.isOperator());
    }

    @Test
    @DisplayName("Should reject authentication with incorrect password")
    void testIncorrectPassword() {
        User user = authService.authenticate("admin", "incorrect_pass");
        assertNull(user, "Authentication must fail on wrong password");
    }

    @Test
    @DisplayName("Should reject authentication for non-existent user")
    void testNonExistentUser() {
        User user = authService.authenticate("ghost_user", "somepassword");
        assertNull(user, "Authentication must fail for non-existent username");
    }

    @Test
    @DisplayName("Should reject null or empty credentials")
    void testEmptyCredentials() {
        assertNull(authService.authenticate("", ""));
        assertNull(authService.authenticate(null, "admin123"));
        assertNull(authService.authenticate("admin", null));
    }

    @Test
    @DisplayName("Should hash password with BCrypt and verify successfully")
    void testPasswordHashing() {
        String raw = "StrongSecret99!";
        String hash = authService.hashPassword(raw);
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$10$"));
        assertTrue(BCrypt.checkpw(raw, hash), "BCrypt checkpw must match generated hash");
    }

    @AfterAll
    static void tearDown() {
        DBConnectionUtil.closePool();
    }
}
