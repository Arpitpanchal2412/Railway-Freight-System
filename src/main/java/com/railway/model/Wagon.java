package com.railway.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Wagon implements Serializable {
    private static final long serialVersionUID = 1L;

    private int wagonId;
    private String wagonNumber;
    private String wagonType;
    private BigDecimal capacityTonnes;
    private Integer currentStationId;
    private String currentStationCode;
    private String currentStationName;
    private String status; // Available, In Transit, At Station, Under Loading, Under Unloading
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Wagon() {
    }

    public Wagon(String wagonNumber, String wagonType, BigDecimal capacityTonnes, Integer currentStationId, String status) {
        this.wagonNumber = wagonNumber;
        this.wagonType = wagonType;
        this.capacityTonnes = capacityTonnes;
        this.currentStationId = currentStationId;
        this.status = status;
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

    public BigDecimal getCapacityTonnes() {
        return capacityTonnes;
    }

    public void setCapacityTonnes(BigDecimal capacityTonnes) {
        this.capacityTonnes = capacityTonnes;
    }

    public Integer getCurrentStationId() {
        return currentStationId;
    }

    public void setCurrentStationId(Integer currentStationId) {
        this.currentStationId = currentStationId;
    }

    public String getCurrentStationCode() {
        return currentStationCode;
    }

    public void setCurrentStationCode(String currentStationCode) {
        this.currentStationCode = currentStationCode;
    }

    public String getCurrentStationName() {
        return currentStationName;
    }

    public void setCurrentStationName(String currentStationName) {
        this.currentStationName = currentStationName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Wagon{" +
                "wagonId=" + wagonId +
                ", wagonNumber='" + wagonNumber + '\'' +
                ", wagonType='" + wagonType + '\'' +
                ", capacityTonnes=" + capacityTonnes +
                ", currentStationCode='" + currentStationCode + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
