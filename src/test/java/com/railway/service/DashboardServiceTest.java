package com.railway.service;

import com.railway.util.DBConnectionUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Dashboard Service & Analytics Metrics Test")
class DashboardServiceTest {

    private static DashboardService dashboardService;

    @BeforeAll
    static void setUp() {
        dashboardService = new DashboardService();
    }

    @Test
    @DisplayName("Should compile complete Admin Dashboard dataset from live database")
    void testAdminDashboardData() {
        DashboardService.AdminDashboardData data = dashboardService.getAdminDashboardData();
        assertNotNull(data, "AdminDashboardData must not be null");

        assertTrue(data.totalWagons >= 8, "Expected at least 8 total wagons");
        assertTrue(data.totalStations >= 6, "Expected at least 6 stations");
        assertTrue(data.totalUsers >= 3, "Expected at least 3 users");
        assertTrue(data.totalDemurrageRevenue.compareTo(BigDecimal.ZERO) > 0, "Revenue should be positive");
        assertNotNull(data.statusChartJson, "Status chart JSON should be populated");
        assertNotNull(data.revenueChartJson, "Revenue chart JSON should be populated");
        assertNotNull(data.recentMovements, "Recent movements list should be populated");
        assertNotNull(data.recentInvoices, "Recent invoices list should be populated");
    }

    @Test
    @DisplayName("Should compile Operator Dashboard data with active station wagons")
    void testOperatorDashboardData() {
        Map<String, Object> data = dashboardService.getOperatorDashboardData(2);
        assertNotNull(data);
        assertTrue(data.containsKey("totalWagons"));
        assertTrue(data.containsKey("wagonsAtStation"));
        assertTrue(data.containsKey("wagonsInTransit"));
        assertTrue(data.containsKey("dwellingMovements"));
        assertTrue(data.containsKey("recentMovements"));
    }

    @Test
    @DisplayName("Should query wagons exceeding free time without SQL errors")
    void testExceedingFreeTimeQuery() {
        List<DashboardService.ExceededDwellWagon> exceeding = dashboardService.getWagonsExceedingFreeTime();
        assertNotNull(exceeding, "Exceeding wagons list should not be null");
        // Active sample movements (e.g. movement 2 arrived at Howrah) will be evaluated
        for (DashboardService.ExceededDwellWagon item : exceeding) {
            assertTrue(item.dwellHours > item.freeHours);
            assertTrue(item.excessHours > 0);
            assertNotNull(item.wagonNumber);
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnectionUtil.closePool();
    }
}
