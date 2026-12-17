package com.railway.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class DemurrageRate implements Serializable {
    private static final long serialVersionUID = 1L;

    private int rateId;
    private String wagonType;
    private BigDecimal freeHours;
    private BigDecimal hourlyRate;
    private Date effectiveDate;
    private boolean active;
    private Integer updatedBy;
    private String updatedByName;
    private Timestamp updatedAt;

    public DemurrageRate() {
    }

    public DemurrageRate(String wagonType, BigDecimal freeHours, BigDecimal hourlyRate, Date effectiveDate, boolean active, Integer updatedBy) {
        this.wagonType = wagonType;
        this.freeHours = freeHours;
        this.hourlyRate = hourlyRate;
        this.effectiveDate = effectiveDate;
        this.active = active;
        this.updatedBy = updatedBy;
    }

    public int getRateId() {
        return rateId;
    }

    public void setRateId(int rateId) {
        this.rateId = rateId;
    }

    public String getWagonType() {
        return wagonType;
    }

    public void setWagonType(String wagonType) {
        this.wagonType = wagonType;
    }

    public BigDecimal getFreeHours() {
        return freeHours;
    }

    public void setFreeHours(BigDecimal freeHours) {
        this.freeHours = freeHours;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public Date getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(Date effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Integer getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Integer updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "DemurrageRate{" +
                "rateId=" + rateId +
                ", wagonType='" + wagonType + '\'' +
                ", freeHours=" + freeHours +
                ", hourlyRate=" + hourlyRate +
                ", active=" + active +
                '}';
    }
}
