package com.railway.service;

import com.railway.dao.*;
import com.railway.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service managing wagon movements, arrival/departure entries, and route tracking.
 */
public class TrackingService {

    private static final Logger logger = LoggerFactory.getLogger(TrackingService.class);

    private final WagonDAO wagonDAO;
    private final StationDAO stationDAO;
    private final MovementDAO movementDAO;
    private final DemurrageRateDAO demurrageRateDAO;
    private final DemurrageChargeDAO demurrageChargeDAO;

    public TrackingService() {
        this.wagonDAO = new WagonDAO();
        this.stationDAO = new StationDAO();
        this.movementDAO = new MovementDAO();
        this.demurrageRateDAO = new DemurrageRateDAO();
        this.demurrageChargeDAO = new DemurrageChargeDAO();
    }

    /**
     * Complete tracking report for a searched wagon.
     */
    public static class WagonTrackingReport {
        public Wagon wagon;
        public Movement activeMovement;
        public List<Movement> movementHistory;
        public DemurrageRate demurrageRate;
        public double currentDwellHours;
        public boolean isOverdue;
    }

    /**
     * Retrieves full tracking profile, active movement, and history for a given wagon.
     */
    public WagonTrackingReport getWagonTrackingProfile(String wagonNumber) {
        if (wagonNumber == null || wagonNumber.trim().isEmpty()) {
            return null;
        }

        Wagon wagon = wagonDAO.findByNumber(wagonNumber.trim());
        if (wagon == null) {
            return null;
        }

        WagonTrackingReport report = new WagonTrackingReport();
        report.wagon = wagon;
        report.activeMovement = movementDAO.findActiveMovementByWagonId(wagon.getWagonId());
        report.movementHistory = movementDAO.findByWagonId(wagon.getWagonId());
        report.demurrageRate = demurrageRateDAO.findByWagonType(wagon.getWagonType());

        if (report.activeMovement != null && report.activeMovement.getArrivalTime() != null 
                && report.activeMovement.getDepartureTime() == null) {
            
            LocalDateTime arrival = report.activeMovement.getArrivalTime().toLocalDateTime();
            Duration duration = Duration.between(arrival, LocalDateTime.now());
            double dwellHours = (double) duration.getSeconds() / 3600.0;
            report.currentDwellHours = Math.round(dwellHours * 10.0) / 10.0;

            if (report.demurrageRate != null) {
                double freeHours = report.demurrageRate.getFreeHours().doubleValue();
                report.isOverdue = (report.currentDwellHours > freeHours);
            }
        }

        return report;
    }

    /**
     * Dispatches an available wagon onto a new journey route.
     */
    public boolean dispatchWagon(int wagonId, int sourceStationId, int destinationStationId, 
                                 int operatorId, String remarks) {
        
        Wagon wagon = wagonDAO.findById(wagonId);
        if (wagon == null) {
            logger.warn("Dispatch failed: Wagon ID {} not found", wagonId);
            return false;
        }

        // Ensure wagon does not already have an open in-transit or arrived movement
        Movement active = movementDAO.findActiveMovementByWagonId(wagonId);
        if (active != null) {
            logger.warn("Dispatch rejected: Wagon {} already has active movement #{}", wagon.getWagonNumber(), active.getMovementId());
            return false;
        }

        Movement movement = new Movement();
        movement.setWagonId(wagonId);
        movement.setSourceStationId(sourceStationId);
        movement.setDestinationStationId(destinationStationId);
        movement.setStatus("IN_TRANSIT");
        movement.setOperatorId(operatorId);
        movement.setRemarks(remarks != null ? remarks.trim() : "Wagon dispatched onto mainline track.");

        boolean created = movementDAO.create(movement);
        if (created) {
            wagonDAO.updateStatusAndStation(wagonId, "In Transit", null);
            logger.info("Wagon {} successfully dispatched from station {} to station {}", 
                    wagon.getWagonNumber(), sourceStationId, destinationStationId);
            return true;
        }

        return false;
    }

    /**
     * Records wagon arrival at destination station.
     */
    public boolean recordArrival(int movementId, Timestamp arrivalTime, String stationStatus, 
                                 int operatorId, String remarks) {
        
        Movement movement = movementDAO.findById(movementId);
        if (movement == null) {
            logger.warn("Arrival failed: Movement ID {} not found", movementId);
            return false;
        }

        if (!"IN_TRANSIT".equalsIgnoreCase(movement.getStatus())) {
            logger.warn("Arrival rejected: Movement ID {} is not in IN_TRANSIT status (current: {})", 
                    movementId, movement.getStatus());
            return false;
        }

        if (arrivalTime == null) {
            arrivalTime = Timestamp.valueOf(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        }

        boolean updated = movementDAO.recordArrival(movementId, arrivalTime, operatorId, remarks);
        if (updated) {
            String newStatus = (stationStatus != null && !stationStatus.trim().isEmpty()) ? stationStatus : "At Station";
            wagonDAO.updateStatusAndStation(movement.getWagonId(), newStatus, movement.getDestinationStationId());
            logger.info("Recorded arrival for Movement #{}, Wagon ID {} at Station ID {}", 
                    movementId, movement.getWagonId(), movement.getDestinationStationId());
            return true;
        }

        return false;
    }

    /**
     * Records wagon departure. Enforces the requirement: PREVENT DEPARTURE WITHOUT A RECORDED ARRIVAL.
     * Computes dwell time and creates demurrage charge record if applicable.
     */
    public DemurrageCharge recordDeparture(int movementId, Timestamp departureTime, int operatorId, String remarks) {
        Movement movement = movementDAO.findById(movementId);
        if (movement == null) {
            throw new IllegalArgumentException("Movement record #" + movementId + " not found.");
        }

        // Functional Requirement Check: Prevent departure without a recorded arrival!
        if (movement.getArrivalTime() == null || !"ARRIVED".equalsIgnoreCase(movement.getStatus())) {
            throw new IllegalStateException("Validation Failure: Cannot record departure without an active recorded arrival!");
        }

        if (departureTime == null) {
            departureTime = Timestamp.valueOf(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        }

        if (departureTime.before(movement.getArrivalTime())) {
            throw new IllegalArgumentException("Departure timestamp cannot precede arrival timestamp!");
        }

        // Update movement record to DEPARTED
        boolean updated = movementDAO.recordDeparture(movementId, departureTime, operatorId, remarks);
        if (!updated) {
            throw new RuntimeException("Failed to update departure record in database.");
        }

        // Mark wagon as Available
        wagonDAO.updateStatusAndStation(movement.getWagonId(), "Available", movement.getDestinationStationId());

        // Perform Demurrage Calculation: Actual Hours - Free Hours = Chargeable Hours
        LocalDateTime arr = movement.getArrivalTime().toLocalDateTime().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime dept = departureTime.toLocalDateTime().truncatedTo(ChronoUnit.SECONDS);
        Duration duration = Duration.between(arr, dept);

        double actualHoursRaw = (double) duration.getSeconds() / 3600.0;
        BigDecimal actualHours = BigDecimal.valueOf(Math.round(actualHoursRaw * 100.0) / 100.0).setScale(2, RoundingMode.HALF_UP);

        // Fetch tariff rate for this wagon type
        DemurrageRate rate = demurrageRateDAO.findByWagonType(movement.getWagonType());
        BigDecimal freeHours = (rate != null) ? rate.getFreeHours() : new BigDecimal("8.00");
        BigDecimal hourlyRate = (rate != null) ? rate.getHourlyRate() : new BigDecimal("150.00");

        BigDecimal chargeableHours = actualHours.subtract(freeHours);
        if (chargeableHours.compareTo(BigDecimal.ZERO) < 0) {
            chargeableHours = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal demurrageAmount = chargeableHours.multiply(hourlyRate).setScale(2, RoundingMode.HALF_UP);

        DemurrageCharge charge = new DemurrageCharge(
                movementId,
                movement.getWagonId(),
                movement.getDestinationStationId(),
                movement.getArrivalTime(),
                departureTime,
                actualHours,
                freeHours,
                chargeableHours,
                hourlyRate,
                demurrageAmount,
                operatorId
        );

        demurrageChargeDAO.create(charge);
        logger.info("Recorded departure for Movement #{}. Dwell: {} hrs, Free: {} hrs, Charge: ₹{}", 
                movementId, actualHours, freeHours, demurrageAmount);

        return charge;
    }
}
