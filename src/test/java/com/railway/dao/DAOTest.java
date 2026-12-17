package com.railway.dao;

import com.railway.model.*;
import com.railway.util.DBConnectionUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("All Models and DAOs Integration Test")
class DAOTest {

    private static UserDAO userDAO;
    private static StationDAO stationDAO;
    private static WagonDAO wagonDAO;
    private static DemurrageRateDAO demurrageRateDAO;
    private static MovementDAO movementDAO;
    private static DemurrageChargeDAO demurrageChargeDAO;
    private static InvoiceDAO invoiceDAO;
    private static PaymentDAO paymentDAO;

    @BeforeAll
    static void setUp() {
        userDAO = new UserDAO();
        stationDAO = new StationDAO();
        wagonDAO = new WagonDAO();
        demurrageRateDAO = new DemurrageRateDAO();
        movementDAO = new MovementDAO();
        demurrageChargeDAO = new DemurrageChargeDAO();
        invoiceDAO = new InvoiceDAO();
        paymentDAO = new PaymentDAO();
    }

    @Test
    @DisplayName("UserDAO: should find admin user and verify credentials")
    void testUserDAO() {
        User admin = userDAO.findByUsername("admin");
        assertNotNull(admin, "Admin user should exist in seed data");
        assertEquals("ADMIN", admin.getRole());
        assertTrue(admin.isAdmin());
        assertTrue(admin.isActive());
        assertTrue(userDAO.countTotal() >= 3);
    }

    @Test
    @DisplayName("StationDAO: should find station by code NDLS and list all")
    void testStationDAO() {
        Station ndls = stationDAO.findByCode("NDLS");
        assertNotNull(ndls, "NDLS station should exist");
        assertEquals("New Delhi Freight Yard", ndls.getStationName());
        List<Station> stations = stationDAO.findAll();
        assertTrue(stations.size() >= 6, "Expected at least 6 stations");
    }

    @Test
    @DisplayName("WagonDAO: should find wagon by number and retrieve status distribution")
    void testWagonDAO() {
        Wagon wagon = wagonDAO.findByNumber("BOXN-70492");
        assertNotNull(wagon, "Wagon BOXN-70492 should exist");
        assertEquals("Open (BOXN)", wagon.getWagonType());
        assertEquals("NDLS", wagon.getCurrentStationCode());

        Map<String, Integer> dist = wagonDAO.getStatusDistribution();
        assertFalse(dist.isEmpty(), "Status distribution should not be empty");
        assertTrue(wagonDAO.countTotal() >= 8);
    }

    @Test
    @DisplayName("DemurrageRateDAO: should find rate for Open (BOXN)")
    void testDemurrageRateDAO() {
        DemurrageRate rate = demurrageRateDAO.findByWagonType("Open (BOXN)");
        assertNotNull(rate, "Demurrage rate for Open (BOXN) should exist");
        assertEquals(new BigDecimal("9.00"), rate.getFreeHours());
        assertEquals(new BigDecimal("150.00"), rate.getHourlyRate());
    }

    @Test
    @DisplayName("MovementDAO: should list movements and active movements")
    void testMovementDAO() {
        List<Movement> movements = movementDAO.findAll();
        assertFalse(movements.isEmpty(), "Movements list should not be empty");
        Movement m1 = movementDAO.findById(1);
        assertNotNull(m1, "Movement 1 should exist");
        assertEquals("BOXN-70492", m1.getWagonNumber());
        assertEquals("DEPARTED", m1.getStatus());
    }

    @Test
    @DisplayName("DemurrageChargeDAO: should verify calculation values for charge 1")
    void testDemurrageChargeDAO() {
        DemurrageCharge charge = demurrageChargeDAO.findById(1);
        assertNotNull(charge, "Demurrage charge 1 should exist");
        assertEquals(new BigDecimal("24.50"), charge.getActualHours());
        assertEquals(new BigDecimal("9.00"), charge.getPermittedFreeHours());
        assertEquals(new BigDecimal("15.50"), charge.getChargeableHours());
        assertEquals(new BigDecimal("2325.00"), charge.getDemurrageAmount());
        
        BigDecimal totalRev = demurrageChargeDAO.getTotalDemurrageRevenue();
        assertTrue(totalRev.compareTo(BigDecimal.ZERO) > 0, "Demurrage revenue should be > 0");
    }

    @Test
    @DisplayName("InvoiceDAO: should verify invoice details and revenue metrics")
    void testInvoiceDAO() {
        Invoice invoice = invoiceDAO.findByInvoiceNumber("INV-2026-0001");
        assertNotNull(invoice, "Invoice INV-2026-0001 should exist");
        assertEquals("Adani Logistics Ltd", invoice.getCustomerName());
        assertEquals(new BigDecimal("2743.50"), invoice.getTotalAmount());
        assertEquals("PAID", invoice.getPaymentStatus());

        assertTrue(invoiceDAO.countPendingInvoices() >= 1);
        assertTrue(invoiceDAO.getTotalPendingAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("PaymentDAO: should verify payment receipt and reference check")
    void testPaymentDAO() {
        List<Payment> payments = paymentDAO.findAll();
        assertFalse(payments.isEmpty(), "Payments list should not be empty");
        Payment p = payments.get(0);
        assertNotNull(p.getTransactionReference());
        assertEquals("SUCCESS", p.getStatus());
        assertTrue(paymentDAO.isReferenceTaken(p.getTransactionReference()));
    }

    @AfterAll
    static void tearDown() {
        DBConnectionUtil.closePool();
    }
}
