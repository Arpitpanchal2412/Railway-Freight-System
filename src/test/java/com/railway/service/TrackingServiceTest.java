package com.railway.service;

import com.railway.dao.MovementDAO;
import com.railway.dao.WagonDAO;
import com.railway.model.DemurrageCharge;
import com.railway.model.Movement;
import com.railway.model.Wagon;
import com.railway.util.DBConnectionUtil;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Wagon Tracking & Departure Demurrage Integration Test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TrackingServiceTest {

    private static TrackingService trackingService;
    private static WagonDAO wagonDAO;
    private static MovementDAO movementDAO;
    private static int testWagonId;
    private static int createdMovementId;
    private static LocalDateTime arrivalTime;

    @BeforeAll
    static void setUp() {
        cleanTestRecords();
        trackingService = new TrackingService();
        wagonDAO = new WagonDAO();
        movementDAO = new MovementDAO();
    }

    private static void cleanTestRecords() {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement(
                    "DELETE c FROM demurrage_charges c JOIN wagons w ON c.wagon_id = w.wagon_id WHERE w.wagon_number LIKE 'TRACK%'")) {
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(
                    "DELETE m FROM movements m JOIN wagons w ON m.wagon_id = w.wagon_id WHERE w.wagon_number LIKE 'TRACK%'")) {
                ps2.executeUpdate();
            }
            try (PreparedStatement ps3 = conn.prepareStatement(
                    "DELETE FROM wagons WHERE wagon_number LIKE 'TRACK%'")) {
                ps3.executeUpdate();
            }
        } catch (Exception ignored) {
        }
    }

    @Test
    @Order(1)
    @DisplayName("Should retrieve full tracking profile and history for BOXN-70492")
    void testTrackingProfile() {
        TrackingService.WagonTrackingReport report = trackingService.getWagonTrackingProfile("BOXN-70492");
        assertNotNull(report, "Tracking report should be found for BOXN-70492");
        assertEquals("BOXN-70492", report.wagon.getWagonNumber());
        assertNotNull(report.movementHistory, "Movement history should not be null");
        assertFalse(report.movementHistory.isEmpty(), "Movement history should contain past journeys");
    }

    @Test
    @Order(2)
    @DisplayName("Should dispatch available wagon onto track")
    void testDispatchWagon() {
        Wagon testWagon = new Wagon("TRACK-TEST-01", "Flat (BRN)", new BigDecimal("61.20"), 1, "Available");
        boolean created = wagonDAO.create(testWagon);
        assertTrue(created, "Test wagon creation must succeed");
        testWagonId = testWagon.getWagonId();
        assertTrue(testWagonId > 0, "Test wagon ID must be > 0");

        boolean dispatched = trackingService.dispatchWagon(testWagonId, 1, 2, 2, "Test journey from NDLS to CSMT");
        assertTrue(dispatched, "Dispatch operation must succeed");

        Wagon updated = wagonDAO.findById(testWagonId);
        assertEquals("In Transit", updated.getStatus());
        assertNull(updated.getCurrentStationId());

        Movement active = movementDAO.findActiveMovementByWagonId(testWagonId);
        assertNotNull(active);
        assertEquals("IN_TRANSIT", active.getStatus());
        createdMovementId = active.getMovementId();
        assertTrue(createdMovementId > 0, "Movement ID must be > 0");
    }

    @Test
    @Order(3)
    @DisplayName("Should enforce requirement: PREVENT DEPARTURE WITHOUT A RECORDED ARRIVAL")
    void testPreventDepartureWithoutArrival() {
        assertThrows(IllegalStateException.class, () -> {
            trackingService.recordDeparture(createdMovementId, Timestamp.valueOf(LocalDateTime.now()), 2, "Illegal early departure");
        }, "Must reject departure if arrival was not previously recorded");
    }

    @Test
    @Order(4)
    @DisplayName("Should record arrival and initialize dwelling status at destination yard")
    void testRecordArrival() {
        arrivalTime = LocalDateTime.now().minusHours(15).truncatedTo(ChronoUnit.SECONDS);
        boolean arrived = trackingService.recordArrival(
                createdMovementId, 
                Timestamp.valueOf(arrivalTime), 
                "Under Unloading", 
                2, 
                "Arrived at CSMT siding line 2");

        assertTrue(arrived, "Recording arrival must succeed");

        Wagon w = wagonDAO.findById(testWagonId);
        assertEquals("Under Unloading", w.getStatus());
        assertEquals(2, w.getCurrentStationId());

        Movement m = movementDAO.findById(createdMovementId);
        assertEquals("ARRIVED", m.getStatus());
        assertNotNull(m.getArrivalTime());
    }

    @Test
    @Order(5)
    @DisplayName("Should record departure and automatically calculate demurrage for excess dwell hours")
    void testRecordDepartureAndDemurrageCalculation() {
        LocalDateTime departureTime = arrivalTime.plusHours(15).truncatedTo(ChronoUnit.SECONDS);
        DemurrageCharge charge = trackingService.recordDeparture(
                createdMovementId, 
                Timestamp.valueOf(departureTime), 
                2, 
                "Discharge complete, departing yard");

        assertNotNull(charge, "Demurrage charge record must be generated");
        assertTrue(charge.getChargeId() > 0, "Charge ID should be generated");
        assertEquals(new BigDecimal("15.00"), charge.getActualHours());
        assertEquals(new BigDecimal("10.00"), charge.getPermittedFreeHours());
        assertEquals(new BigDecimal("5.00"), charge.getChargeableHours());
        assertEquals(new BigDecimal("140.00"), charge.getHourlyRate());
        assertEquals(new BigDecimal("700.00"), charge.getDemurrageAmount());

        Wagon w = wagonDAO.findById(testWagonId);
        assertEquals("Available", w.getStatus());

        Movement m = movementDAO.findById(createdMovementId);
        assertEquals("DEPARTED", m.getStatus());
        assertNotNull(m.getDepartureTime());
    }

    @AfterAll
    static void cleanUp() {
        cleanTestRecords();
        DBConnectionUtil.closePool();
    }
}
