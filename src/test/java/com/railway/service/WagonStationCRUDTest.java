package com.railway.service;

import com.railway.dao.StationDAO;
import com.railway.dao.WagonDAO;
import com.railway.model.Station;
import com.railway.model.Wagon;
import com.railway.util.DBConnectionUtil;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Wagon & Station CRUD Operations Test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class WagonStationCRUDTest {

    private static StationDAO stationDAO;
    private static WagonDAO wagonDAO;
    private static int createdStationId;
    private static int createdWagonId;

    @BeforeAll
    static void setUp() {
        stationDAO = new StationDAO();
        wagonDAO = new WagonDAO();
    }

    @Test
    @Order(1)
    @DisplayName("Should create new station and reject duplicate station code")
    void testStationCreateAndDuplicateCheck() {
        Station stn = new Station("TST1", "Test Junction Yard", "Kanpur, UP", "Prayagraj", "North Central Railway");
        boolean created = stationDAO.create(stn);
        assertTrue(created, "Station creation should succeed");
        assertTrue(stn.getStationId() > 0, "Station ID should be generated");
        createdStationId = stn.getStationId();

        // Check duplicate code detection
        assertTrue(stationDAO.isCodeTaken("TST1", 0), "Duplicate code check should return true");
        assertFalse(stationDAO.isCodeTaken("TST1", createdStationId), "Should exclude self on update check");
    }

    @Test
    @Order(2)
    @DisplayName("Should update existing station details")
    void testStationUpdate() {
        Station stn = stationDAO.findById(createdStationId);
        assertNotNull(stn);
        stn.setStationName("Updated Kanpur Freight Yard");
        stn.setLocation("Kanpur Metro, UP");

        boolean updated = stationDAO.update(stn);
        assertTrue(updated, "Station update should succeed");

        Station fetched = stationDAO.findById(createdStationId);
        assertEquals("Updated Kanpur Freight Yard", fetched.getStationName());
        assertEquals("Kanpur Metro, UP", fetched.getLocation());
    }

    @Test
    @Order(3)
    @DisplayName("Should create new wagon and reject duplicate wagon number")
    void testWagonCreateAndDuplicateCheck() {
        Wagon w = new Wagon("TEST-WAG-99", "Open (BOXN)", new BigDecimal("62.50"), createdStationId, "Available");
        boolean created = wagonDAO.create(w);
        assertTrue(created, "Wagon creation should succeed");
        assertTrue(w.getWagonId() > 0, "Wagon ID should be generated");
        createdWagonId = w.getWagonId();

        // Check duplicate wagon number
        assertTrue(wagonDAO.isNumberTaken("TEST-WAG-99", 0), "Duplicate wagon number check should be true");
        assertFalse(wagonDAO.isNumberTaken("TEST-WAG-99", createdWagonId), "Should exclude self on update check");
    }

    @Test
    @Order(4)
    @DisplayName("Should update wagon status and station allocation")
    void testWagonUpdate() {
        Wagon w = wagonDAO.findById(createdWagonId);
        assertNotNull(w);
        w.setStatus("Under Loading");
        w.setCapacityTonnes(new BigDecimal("63.00"));

        boolean updated = wagonDAO.update(w);
        assertTrue(updated, "Wagon update should succeed");

        Wagon fetched = wagonDAO.findById(createdWagonId);
        assertEquals("Under Loading", fetched.getStatus());
        assertEquals(new BigDecimal("63.00"), fetched.getCapacityTonnes());
    }

    @Test
    @Order(5)
    @DisplayName("Should safely delete test wagon and station")
    void testWagonAndStationDelete() {
        boolean wagonDeleted = wagonDAO.delete(createdWagonId);
        assertTrue(wagonDeleted, "Test wagon deletion should succeed");
        assertNull(wagonDAO.findById(createdWagonId), "Deleted wagon should no longer exist");

        boolean stationDeleted = stationDAO.delete(createdStationId);
        assertTrue(stationDeleted, "Test station deletion should succeed");
        assertNull(stationDAO.findById(createdStationId), "Deleted station should no longer exist");
    }

    @AfterAll
    static void tearDown() {
        DBConnectionUtil.closePool();
    }
}
