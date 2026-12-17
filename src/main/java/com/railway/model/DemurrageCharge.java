package com.railway.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class DemurrageCharge implements Serializable {
    private static final long serialVersionUID = 1L;

    private int chargeId;
    private int movementId;
    private int wagonId;
    private String wagonNumber;
    private String wagonType;
    private int stationId;
    private String stationCode;
    private String stationName;
    private Timestamp arrivalTime;
    private Timestamp departureTime;
    private BigDecimal actualHours;
    private BigDecimal permittedFreeHours;
    private BigDecimal chargeableHours;
    private BigDecimal hourlyRate;
    private BigDecimal demurrageAmount;
    private Timestamp calculationTime;
    private Integer calculatedBy;
    private String calculatedByName;

    public DemurrageCharge() {
    }

    public DemurrageCharge(int movementId, int wagonId, int stationId, Timestamp arrivalTime, 
                           Timestamp departureTime, BigDecimal actualHours, BigDecimal permittedFreeHours, 
                           BigDecimal chargeableHours, BigDecimal hourlyRate, BigDecimal demurrageAmount, 
                           Integer calculatedBy) {
        this.movementId = movementId;
        this.wagonId = wagonId;
        this.stationId = stationId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.actualHours = actualHours;
        this.permittedFreeHours = permittedFreeHours;
        this.chargeableHours = chargeableHours;
        this.hourlyRate = hourlyRate;
        this.demurrageAmount = demurrageAmount;
        this.calculatedBy = calculatedBy;
    }

    public int getChargeId() {
        return chargeId;
    }

    public void setChargeId(int chargeId) {
        this.chargeId = chargeId;
    }

    public int getMovementId() {
        return movementId;
    }

    public void setMovementId(int movementId) {
        this.movementId = movementId;
    }

    public int getWagonId() {
        return wagonId;
    }

    public void setWagonId(int wagonId) {
        this.wagonId = wagonId;
    }

    public String getWagonNumber() {
        return wagonNumber;
    }

    public void setWagonNumber(String wagonNumber) {
        this.wagonNumber = wagonNumber;
    }

    public String getWagonType() {
        return wagonType;
    }

    public void setWagonType(String wagonType) {
        this.wagonType = wagonType;
    }

    public int getStationId() {
        return stationId;
    }

    public void setStationId(int stationId) {
        this.stationId = stationId;
    }

    public String getStationCode() {
        return stationCode;
    }

    public void setStationCode(String stationCode) {
        this.stationCode = stationCode;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public Timestamp getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(Timestamp arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public Timestamp getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(Timestamp departureTime) {
        this.departureTime = departureTime;
    }

    public BigDecimal getActualHours() {
        return actualHours;
    }

    public void setActualHours(BigDecimal actualHours) {
        this.actualHours = actualHours;
    }

    public BigDecimal getPermittedFreeHours() {
        return permittedFreeHours;
    }

    public void setPermittedFreeHours(BigDecimal permittedFreeHours) {
        this.permittedFreeHours = permittedFreeHours;
    }

    public BigDecimal getChargeableHours() {
        return chargeableHours;
    }

    public void setChargeableHours(BigDecimal chargeableHours) {
        this.chargeableHours = chargeableHours;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getDemurrageAmount() {
        return demurrageAmount;
    }

    public void setDemurrageAmount(BigDecimal demurrageAmount) {
        this.demurrageAmount = demurrageAmount;
    }

    public Timestamp getCalculationTime() {
        return calculationTime;
    }

    public void setCalculationTime(Timestamp calculationTime) {
        this.calculationTime = calculationTime;
    }

    public Integer getCalculatedBy() {
        return calculatedBy;
    }

    public void setCalculatedBy(Integer calculatedBy) {
        this.calculatedBy = calculatedBy;
    }

    public String getCalculatedByName() {
        return calculatedByName;
    }

    public void setCalculatedByName(String calculatedByName) {
        this.calculatedByName = calculatedByName;
    }

    @Override
    public String toString() {
        return "DemurrageCharge{" +
                "chargeId=" + chargeId +
                ", movementId=" + movementId +
                ", wagonNumber='" + wagonNumber + '\'' +
                ", actualHours=" + actualHours +
                ", chargeableHours=" + chargeableHours +
                ", demurrageAmount=" + demurrageAmount +
                '}';
    }
}
