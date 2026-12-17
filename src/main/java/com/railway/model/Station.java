package com.railway.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class Station implements Serializable {
    private static final long serialVersionUID = 1L;

    private int stationId;
    private String stationCode;
    private String stationName;
    private String location;
    private String division;
    private String zone;
    private Timestamp createdAt;

    public Station() {
    }

    public Station(String stationCode, String stationName, String location, String division, String zone) {
        this.stationCode = stationCode;
        this.stationName = stationName;
        this.location = location;
        this.division = division;
        this.zone = zone;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDivision() {
        return division;
    }

    public void setDivision(String division) {
        this.division = division;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Station{" +
                "stationId=" + stationId +
                ", stationCode='" + stationCode + '\'' +
                ", stationName='" + stationName + '\'' +
                ", location='" + location + '\'' +
                ", division='" + division + '\'' +
                ", zone='" + zone + '\'' +
                '}';
    }
}
