package com.railway.service;

import com.railway.dao.DemurrageChargeDAO;
import com.railway.dao.DemurrageRateDAO;
import com.railway.dao.MovementDAO;
import com.railway.model.DemurrageCharge;
import com.railway.model.DemurrageRate;
import com.railway.model.Movement;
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
 * Service implementing the Automated Railway Demurrage Calculation Engine.
 * Formula:
 *   Chargeable Hours = Actual Occupancy Hours - Permitted Free Hours (Min 0)
 *   Demurrage Amount = Chargeable Hours * Hourly Demurrage Rate
 */
public class DemurrageService {

    private static final Logger logger = LoggerFactory.getLogger(DemurrageService.class);

    private final DemurrageRateDAO demurrageRateDAO;
    private final DemurrageChargeDAO demurrageChargeDAO;
    private final MovementDAO movementDAO;

    public DemurrageService() {
        this.demurrageRateDAO = new DemurrageRateDAO();
        this.demurrageChargeDAO = new DemurrageChargeDAO();
        this.movementDAO = new MovementDAO();
    }

    /**
     * DTO containing the complete itemized breakdown of a demurrage calculation.
     */
    public static class DemurrageBreakdown {
        public String wagonType;
        public LocalDateTime arrivalTime;
        public LocalDateTime departureTime;
        public BigDecimal actualHours;
        public BigDecimal permittedFreeHours;
        public BigDecimal chargeableHours;
        public BigDecimal hourlyRate;
        public BigDecimal demurrageAmount;
        public boolean isExceeded;
    }

    /**
     * Performs pure mathematical calculation using Java Date/Time API.
     * Guarantees non-negative charges.
     *
     * @param arrival arrival timestamp
     * @param departure departure timestamp
     * @param wagonType wagon classification (e.g. Open (BOXN), Tank (BTPN))
     * @return DemurrageBreakdown itemized breakdown
     */
    public DemurrageBreakdown calculate(LocalDateTime arrival, LocalDateTime departure, String wagonType) {
        if (arrival == null || departure == null) {
            throw new IllegalArgumentException("Arrival and Departure timestamps cannot be null.");
        }

        if (departure.isBefore(arrival)) {
            throw new IllegalArgumentException("Departure timestamp cannot precede arrival timestamp.");
        }

        DemurrageBreakdown breakdown = new DemurrageBreakdown();
        breakdown.wagonType = wagonType;
        breakdown.arrivalTime = arrival.truncatedTo(ChronoUnit.SECONDS);
        breakdown.departureTime = departure.truncatedTo(ChronoUnit.SECONDS);

        // Accurate Duration in seconds converted to decimal hours
        Duration duration = Duration.between(breakdown.arrivalTime, breakdown.departureTime);
        double actualHoursRaw = (double) duration.getSeconds() / 3600.0;
        breakdown.actualHours = BigDecimal.valueOf(Math.round(actualHoursRaw * 100.0) / 100.0).setScale(2, RoundingMode.HALF_UP);

        // Retrieve tariff configuration for this rolling stock type
        DemurrageRate rate = (wagonType != null) ? demurrageRateDAO.findByWagonType(wagonType.trim()) : null;
        breakdown.permittedFreeHours = (rate != null) ? rate.getFreeHours() : new BigDecimal("8.00").setScale(2, RoundingMode.HALF_UP);
        breakdown.hourlyRate = (rate != null) ? rate.getHourlyRate() : new BigDecimal("150.00").setScale(2, RoundingMode.HALF_UP);

        // Core Formula: Chargeable Hours = Actual Occupancy - Permitted Free Hours
        BigDecimal excess = breakdown.actualHours.subtract(breakdown.permittedFreeHours);
        if (excess.compareTo(BigDecimal.ZERO) > 0) {
            breakdown.chargeableHours = excess.setScale(2, RoundingMode.HALF_UP);
            breakdown.isExceeded = true;
        } else {
            // Strict requirement: Never calculate negative charges!
            breakdown.chargeableHours = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            breakdown.isExceeded = false;
        }

        // Demurrage Amount = Chargeable Hours * Hourly Demurrage Rate
        breakdown.demurrageAmount = breakdown.chargeableHours.multiply(breakdown.hourlyRate).setScale(2, RoundingMode.HALF_UP);

        logger.debug("Calculated demurrage for {}: Actual: {}h, Free: {}h, Chargeable: {}h, Rate: ₹{}, Amount: ₹{}",
                wagonType, breakdown.actualHours, breakdown.permittedFreeHours, 
                breakdown.chargeableHours, breakdown.hourlyRate, breakdown.demurrageAmount);

        return breakdown;
    }

    /**
     * Calculates and persists a demurrage charge record for a completed movement.
     */
    public DemurrageCharge calculateAndPersist(int movementId, LocalDateTime departureTime, int operatorId) {
        Movement movement = movementDAO.findById(movementId);
        if (movement == null) {
            throw new IllegalArgumentException("Movement #" + movementId + " not found.");
        }

        if (movement.getArrivalTime() == null) {
            throw new IllegalStateException("Cannot calculate demurrage: Arrival timestamp is missing for Movement #" + movementId);
        }

        // Check if charge is already generated to prevent duplicates
        DemurrageCharge existing = demurrageChargeDAO.findByMovementId(movementId);
        if (existing != null) {
            logger.info("Demurrage charge already exists for Movement #{}: Charge #{}", movementId, existing.getChargeId());
            return existing;
        }

        LocalDateTime arr = movement.getArrivalTime().toLocalDateTime();
        DemurrageBreakdown breakdown = calculate(arr, departureTime, movement.getWagonType());

        DemurrageCharge charge = new DemurrageCharge(
                movementId,
                movement.getWagonId(),
                movement.getDestinationStationId(),
                Timestamp.valueOf(breakdown.arrivalTime),
                Timestamp.valueOf(breakdown.departureTime),
                breakdown.actualHours,
                breakdown.permittedFreeHours,
                breakdown.chargeableHours,
                breakdown.hourlyRate,
                breakdown.demurrageAmount,
                operatorId
        );

        boolean created = demurrageChargeDAO.create(charge);
        if (!created) {
            throw new RuntimeException("Failed to persist demurrage charge record into database.");
        }

        return charge;
    }

    public List<DemurrageCharge> getAllCharges() {
        return demurrageChargeDAO.findAll();
    }

    public DemurrageCharge getChargeById(int chargeId) {
        return demurrageChargeDAO.findById(chargeId);
    }

    public List<DemurrageRate> getAllRates() {
        return demurrageRateDAO.findAll();
    }

    public DemurrageRate getRateById(int rateId) {
        return demurrageRateDAO.findById(rateId);
    }

    public boolean updateRate(DemurrageRate rate) {
        return demurrageRateDAO.update(rate);
    }

    public boolean createRate(DemurrageRate rate) {
        return demurrageRateDAO.create(rate);
    }
}
