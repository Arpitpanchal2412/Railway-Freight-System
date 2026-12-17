package com.railway.dao;

import com.railway.model.Station;
import com.railway.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StationDAO {
    private static final Logger logger = LoggerFactory.getLogger(StationDAO.class);

    public Station findById(int stationId) {
        String sql = "SELECT * FROM stations WHERE station_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStation(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding station by ID {}: {}", stationId, e.getMessage(), e);
        }
        return null;
    }

    public Station findByCode(String stationCode) {
        String sql = "SELECT * FROM stations WHERE UPPER(station_code) = UPPER(?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stationCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStation(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding station by code {}: {}", stationCode, e.getMessage(), e);
        }
        return null;
    }

    public List<Station> findAll() {
        List<Station> list = new ArrayList<>();
        String sql = "SELECT * FROM stations ORDER BY station_name ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToStation(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all stations: {}", e.getMessage(), e);
        }
        return list;
    }

    public boolean create(Station station) {
        String sql = "INSERT INTO stations (station_code, station_name, location, division, zone) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, station.getStationCode().toUpperCase().trim());
            ps.setString(2, station.getStationName().trim());
            ps.setString(3, station.getLocation().trim());
            ps.setString(4, station.getDivision().trim());
            ps.setString(5, station.getZone().trim());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        station.setStationId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating station: {}", e.getMessage(), e);
        }
        return false;
    }

    public boolean update(Station station) {
        String sql = "UPDATE stations SET station_code = ?, station_name = ?, location = ?, division = ?, zone = ? WHERE station_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, station.getStationCode().toUpperCase().trim());
            ps.setString(2, station.getStationName().trim());
            ps.setString(3, station.getLocation().trim());
            ps.setString(4, station.getDivision().trim());
            ps.setString(5, station.getZone().trim());
            ps.setInt(6, station.getStationId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating station ID {}: {}", station.getStationId(), e.getMessage(), e);
        }
        return false;
    }

    public boolean delete(int stationId) {
        String sql = "DELETE FROM stations WHERE station_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting station ID {}: {}", stationId, e.getMessage(), e);
        }
        return false;
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM stations";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting stations: {}", e.getMessage(), e);
        }
        return 0;
    }

    public boolean isCodeTaken(String code, int excludeStationId) {
        String sql = "SELECT COUNT(*) FROM stations WHERE UPPER(station_code) = UPPER(?) AND station_id != ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setInt(2, excludeStationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking station code uniqueness: {}", e.getMessage(), e);
        }
        return false;
    }

    private Station mapResultSetToStation(ResultSet rs) throws SQLException {
        Station station = new Station();
        station.setStationId(rs.getInt("station_id"));
        station.setStationCode(rs.getString("station_code"));
        station.setStationName(rs.getString("station_name"));
        station.setLocation(rs.getString("location"));
        station.setDivision(rs.getString("division"));
        station.setZone(rs.getString("zone"));
        station.setCreatedAt(rs.getTimestamp("created_at"));
        return station;
    }
}
