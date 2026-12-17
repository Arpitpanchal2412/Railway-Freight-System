package com.railway.dao;

import com.railway.model.Wagon;
import com.railway.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WagonDAO {
    private static final Logger logger = LoggerFactory.getLogger(WagonDAO.class);

    private static final String BASE_SELECT = 
            "SELECT w.*, s.station_code, s.station_name " +
            "FROM wagons w " +
            "LEFT JOIN stations s ON w.current_station_id = s.station_id ";

    public Wagon findById(int wagonId) {
        String sql = BASE_SELECT + "WHERE w.wagon_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, wagonId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToWagon(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding wagon by ID {}: {}", wagonId, e.getMessage(), e);
        }
        return null;
    }

    public Wagon findByNumber(String wagonNumber) {
        String sql = BASE_SELECT + "WHERE UPPER(w.wagon_number) = UPPER(?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, wagonNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToWagon(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding wagon by number {}: {}", wagonNumber, e.getMessage(), e);
        }
        return null;
    }

    public List<Wagon> findAll() {
        List<Wagon> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY w.wagon_number ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToWagon(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all wagons: {}", e.getMessage(), e);
        }
        return list;
    }

    public List<Wagon> findByStatus(String status) {
        List<Wagon> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE w.status = ? ORDER BY w.wagon_number ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToWagon(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding wagons by status {}: {}", status, e.getMessage(), e);
        }
        return list;
    }

    public List<Wagon> findByStation(int stationId) {
        List<Wagon> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE w.current_station_id = ? ORDER BY w.wagon_number ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToWagon(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding wagons by station ID {}: {}", stationId, e.getMessage(), e);
        }
        return list;
    }

    public boolean create(Wagon wagon) {
        String sql = "INSERT INTO wagons (wagon_number, wagon_type, capacity_tonnes, current_station_id, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, wagon.getWagonNumber().toUpperCase().trim());
            ps.setString(2, wagon.getWagonType());
            ps.setBigDecimal(3, wagon.getCapacityTonnes());
            if (wagon.getCurrentStationId() != null && wagon.getCurrentStationId() > 0) {
                ps.setInt(4, wagon.getCurrentStationId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, wagon.getStatus());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        wagon.setWagonId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating wagon: {}", e.getMessage(), e);
        }
        return false;
    }

    public boolean update(Wagon wagon) {
        String sql = "UPDATE wagons SET wagon_number = ?, wagon_type = ?, capacity_tonnes = ?, current_station_id = ?, status = ? WHERE wagon_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, wagon.getWagonNumber().toUpperCase().trim());
            ps.setString(2, wagon.getWagonType());
            ps.setBigDecimal(3, wagon.getCapacityTonnes());
            if (wagon.getCurrentStationId() != null && wagon.getCurrentStationId() > 0) {
                ps.setInt(4, wagon.getCurrentStationId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, wagon.getStatus());
            ps.setInt(6, wagon.getWagonId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating wagon ID {}: {}", wagon.getWagonId(), e.getMessage(), e);
        }
        return false;
    }

    public boolean updateStatusAndStation(int wagonId, String status, Integer stationId) {
        String sql = "UPDATE wagons SET status = ?, current_station_id = ? WHERE wagon_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            if (stationId != null && stationId > 0) {
                ps.setInt(2, stationId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, wagonId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating status & station for wagon ID {}: {}", wagonId, e.getMessage(), e);
        }
        return false;
    }

    public boolean delete(int wagonId) {
        String sql = "DELETE FROM wagons WHERE wagon_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, wagonId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting wagon ID {}: {}", wagonId, e.getMessage(), e);
        }
        return false;
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM wagons";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting wagons: {}", e.getMessage(), e);
        }
        return 0;
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM wagons WHERE status = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting wagons by status {}: {}", status, e.getMessage(), e);
        }
        return 0;
    }

    public Map<String, Integer> getStatusDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) AS cnt FROM wagons GROUP BY status";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("status"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            logger.error("Error getting wagon status distribution: {}", e.getMessage(), e);
        }
        return map;
    }

    public Map<String, Integer> getTypeDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT wagon_type, COUNT(*) AS cnt FROM wagons GROUP BY wagon_type";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("wagon_type"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            logger.error("Error getting wagon type distribution: {}", e.getMessage(), e);
        }
        return map;
    }

    public boolean isNumberTaken(String wagonNumber, int excludeWagonId) {
        String sql = "SELECT COUNT(*) FROM wagons WHERE UPPER(wagon_number) = UPPER(?) AND wagon_id != ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, wagonNumber);
            ps.setInt(2, excludeWagonId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking wagon number uniqueness: {}", e.getMessage(), e);
        }
        return false;
    }

    private Wagon mapResultSetToWagon(ResultSet rs) throws SQLException {
        Wagon wagon = new Wagon();
        wagon.setWagonId(rs.getInt("wagon_id"));
        wagon.setWagonNumber(rs.getString("wagon_number"));
        wagon.setWagonType(rs.getString("wagon_type"));
        wagon.setCapacityTonnes(rs.getBigDecimal("capacity_tonnes"));
        int stationId = rs.getInt("current_station_id");
        if (rs.wasNull()) {
            wagon.setCurrentStationId(null);
        } else {
            wagon.setCurrentStationId(stationId);
        }
        wagon.setCurrentStationCode(rs.getString("station_code"));
        wagon.setCurrentStationName(rs.getString("station_name"));
        wagon.setStatus(rs.getString("status"));
        wagon.setCreatedAt(rs.getTimestamp("created_at"));
        wagon.setUpdatedAt(rs.getTimestamp("updated_at"));
        return wagon;
    }
}
