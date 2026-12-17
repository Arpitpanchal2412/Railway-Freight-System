package com.railway.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Database Connection & JDBC Connectivity Test")
class DBConnectionTest {

    @Test
    @DisplayName("Should successfully acquire connection from HikariCP pool")
    void testConnectionAcquisition() throws SQLException {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            assertFalse(conn.isClosed(), "Connection should be active and open");
            assertTrue(conn.isValid(2), "Connection should be valid within timeout");
        }
    }

    @Test
    @DisplayName("Should execute basic ping query SELECT 1")
    void testPingQuery() throws SQLException {
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 AS ping");
             ResultSet rs = ps.executeQuery()) {
            
            assertTrue(rs.next(), "Result set should have at least one record");
            assertEquals(1, rs.getInt("ping"), "Ping query should return 1");
        }
    }

    @Test
    @DisplayName("Should query sample users table in railway_freight_db")
    void testUsersQuery() throws SQLException {
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) AS total_users FROM users WHERE status = 'ACTIVE'");
             ResultSet rs = ps.executeQuery()) {
            
            assertTrue(rs.next(), "Should retrieve count of active users");
            int totalUsers = rs.getInt("total_users");
            assertTrue(totalUsers >= 3, "Expected at least 3 active seed users, found: " + totalUsers);
        }
    }

    @Test
    @DisplayName("Should query stations and wagons relationships")
    void testStationsAndWagonsQuery() throws SQLException {
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT w.wagon_number, s.station_code " +
                     "FROM wagons w " +
                     "LEFT JOIN stations s ON w.current_station_id = s.station_id " +
                     "LIMIT 5");
             ResultSet rs = ps.executeQuery()) {
            
            int count = 0;
            while (rs.next()) {
                count++;
                assertNotNull(rs.getString("wagon_number"), "Wagon number should not be null");
            }
            assertTrue(count > 0, "Expected at least one wagon record retrieved");
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnectionUtil.closePool();
    }
}
