package com.railway.service;

import com.railway.model.DemurrageRate;
import com.railway.util.DBConnectionUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Demurrage Service & Tariff Engine Test")
class DemurrageServiceTest {

    private static DemurrageService demurrageService;

    @BeforeAll
    static void setUp() {
        demurrageService = new DemurrageService();
    }

    @Test
    @DisplayName("Should calculate exact demurrage: 24h dwell on Open (BOXN) with 9h free @ ₹150/h = ₹2250")
    void testStandardDemurrageCalculation() {
        LocalDateTime arrival = LocalDateTime.of(2026, 11, 10, 8, 0);
        LocalDateTime departure = arrival.plusHours(24);

        DemurrageService.DemurrageBreakdown result = demurrageService.calculate(arrival, departure, "Open (BOXN)");

        assertNotNull(result);
        assertEquals(new BigDecimal("24.00"), result.actualHours);
        assertEquals(new BigDecimal("9.00"), result.permittedFreeHours);
        assertEquals(new BigDecimal("15.00"), result.chargeableHours);
        assertEquals(new BigDecimal("150.00"), result.hourlyRate);
        assertEquals(new BigDecimal("2250.00"), result.demurrageAmount);
        assertTrue(result.isExceeded);
    }

    @Test
    @DisplayName("Requirement: NEVER calculate negative charges when wagon departs within free hours")
    void testZeroChargesWithinFreeTime() {
        LocalDateTime arrival = LocalDateTime.of(2026, 11, 10, 8, 0);
        LocalDateTime departure = arrival.plusHours(5); // 5 hours dwell (free time is 9 hours)

        DemurrageService.DemurrageBreakdown result = demurrageService.calculate(arrival, departure, "Open (BOXN)");

        assertNotNull(result);
        assertEquals(new BigDecimal("5.00"), result.actualHours);
        assertEquals(new BigDecimal("9.00"), result.permittedFreeHours);
        assertEquals(new BigDecimal("0.00"), result.chargeableHours, "Chargeable hours must be 0.00 when dwell <= free time");
        assertEquals(new BigDecimal("0.00"), result.demurrageAmount, "Demurrage amount must be 0.00 when dwell <= free time");
        assertFalse(result.isExceeded);
    }

    @Test
    @DisplayName("Should reject invalid chronological timestamps (departure before arrival)")
    void testChronologicalValidation() {
        LocalDateTime arrival = LocalDateTime.of(2026, 11, 10, 12, 0);
        LocalDateTime departure = arrival.minusHours(2);

        assertThrows(IllegalArgumentException.class, () -> {
            demurrageService.calculate(arrival, departure, "Covered (BCNA)");
        }, "Departure preceding arrival must throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Should dynamically apply updated tariff rates configured by Admin")
    void testDynamicTariffUpdate() {
        DemurrageRate originalRate = demurrageService.getAllRates().stream()
                .filter(r -> "Tank (BTPN)".equalsIgnoreCase(r.getWagonType()))
                .findFirst().orElseThrow();

        BigDecimal originalFree = originalRate.getFreeHours();
        BigDecimal originalHourly = originalRate.getHourlyRate();

        try {
            // Update rate: Free 5.0h, Hourly ₹250.00
            originalRate.setFreeHours(new BigDecimal("5.00"));
            originalRate.setHourlyRate(new BigDecimal("250.00"));
            boolean updated = demurrageService.updateRate(originalRate);
            assertTrue(updated);

            // Re-calculate 8 hours dwell
            LocalDateTime arrival = LocalDateTime.of(2026, 11, 10, 0, 0);
            LocalDateTime departure = arrival.plusHours(8);

            DemurrageService.DemurrageBreakdown calc = demurrageService.calculate(arrival, departure, "Tank (BTPN)");
            assertEquals(new BigDecimal("5.00"), calc.permittedFreeHours);
            assertEquals(new BigDecimal("3.00"), calc.chargeableHours);
            assertEquals(new BigDecimal("250.00"), calc.hourlyRate);
            assertEquals(new BigDecimal("750.00"), calc.demurrageAmount); // 3h * 250 = 750

        } finally {
            // Restore original tariff rate
            originalRate.setFreeHours(originalFree);
            originalRate.setHourlyRate(originalHourly);
            demurrageService.updateRate(originalRate);
        }
    }

    @AfterAll
    static void tearDown() {
        DBConnectionUtil.closePool();
    }
}
