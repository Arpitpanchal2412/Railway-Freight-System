package com.railway.dao;

import com.railway.model.Movement;
import com.railway.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovementDAO {
    private static final Logger logger = LoggerFactory.getLogger(MovementDAO.class);

    private static final String BASE_SELECT = 
            "SELECT m.*, w.wagon_number, w.wagon_type, " +
            "src.station_code AS src_code, src.station_name AS src_name, " +
            "dest.station_code AS dest_code, dest.station_name AS dest_name, " +
            "u.full_name AS operator_name " +
            "FROM movements m " +
            "JOIN wagons w ON m.wagon_id = w.wagon_id " +
            "JOIN stations src ON m.source_station_id = src.station_id " +
            "JOIN stations dest ON m.destination_station_id = dest.station_id " +
            "LEFT JOIN users u ON m.operator_id = u.user_id ";

    public Movement findById(int movementId) {
        String sql = BASE_SELECT + "WHERE m.movement_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movementId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMovement(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding movement by ID {}: {}", movementId, e.getMessage(), e);
        }
        return null;
    }

    public Movement findActiveMovementByWagonId(int wagonId) {
        String sql = BASE_SELECT + "WHERE m.wagon_id = ? AND m.status != 'DEPARTED' ORDER BY m.movement_id DESC LIMIT 1";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, wagonId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMovement(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding active movement for wagon ID {}: {}", wagonId, e.getMessage(), e);
        }
        return null;
    }

    public List<Movement> findByWagonId(int wagonId) {
        List<Movement> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE m.wagon_id = ? ORDER BY m.created_at DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, wagonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToMovement(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding movement history for wagon ID {}: {}", wagonId, e.getMessage(), e);
        }
        return list;
    }

    public List<Movement> findAll() {
        List<Movement> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY m.movement_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToMovement(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all movements: {}", e.getMessage(), e);
        }
        return list;
    }

    public List<Movement> findRecent(int limit) {
        List<Movement> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY m.movement_id DESC LIMIT ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToMovement(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving recent movements: {}", e.getMessage(), e);
        }
        return list;
    }

    public List<Movement> findActiveAtStation() {
        List<Movement> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE m.status = 'ARRIVED' AND m.departure_time IS NULL ORDER BY m.arrival_time ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToMovement(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving active dwelling movements: {}", e.getMessage(), e);
        }
        return list;
    }

    public boolean create(Movement movement) {
        String sql = "INSERT INTO movements (wagon_id, source_station_id, destination_station_id, arrival_time, departure_time, status, operator_id, remarks) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, movement.getWagonId());
            ps.setInt(2, movement.getSourceStationId());
            ps.setInt(3, movement.getDestinationStationId());
            ps.setTimestamp(4, movement.getArrivalTime());
            ps.setTimestamp(5, movement.getDepartureTime());
            ps.setString(6, movement.getStatus());
            if (movement.getOperatorId() != null && movement.getOperatorId() > 0) {
                ps.setInt(7, movement.getOperatorId());
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            ps.setString(8, movement.getRemarks());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        movement.setMovementId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating movement: {}", e.getMessage(), e);
        }
        return false;
    }

    public boolean recordArrival(int movementId, Timestamp arrivalTime, int operatorId, String remarks) {
        String sql = "UPDATE movements SET arrival_time = ?, status = 'ARRIVED', operator_id = ?, remarks = ? WHERE movement_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, arrivalTime);
            ps.setInt(2, operatorId);
            ps.setString(3, remarks);
            ps.setInt(4, movementId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error recording arrival for movement ID {}: {}", movementId, e.getMessage(), e);
        }
        return false;
    }

    public boolean recordDeparture(int movementId, Timestamp departureTime, int operatorId, String remarks) {
        String sql = "UPDATE movements SET departure_time = ?, status = 'DEPARTED', operator_id = ?, remarks = ? WHERE movement_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, departureTime);
            ps.setInt(2, operatorId);
            ps.setString(3, remarks);
            ps.setInt(4, movementId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error recording departure for movement ID {}: {}", movementId, e.getMessage(), e);
        }
        return false;
    }

    public int countInTransit() {
        String sql = "SELECT COUNT(*) FROM movements WHERE status = 'IN_TRANSIT'";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting in-transit movements: {}", e.getMessage(), e);
        }
        return 0;
    }

    public int countAtStation() {
        String sql = "SELECT COUNT(*) FROM movements WHERE status = 'ARRIVED'";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting at-station movements: {}", e.getMessage(), e);
        }
        return 0;
    }

    private Movement mapResultSetToMovement(ResultSet rs) throws SQLException {
        Movement m = new Movement();
        m.setMovementId(rs.getInt("movement_id"));
        m.setWagonId(rs.getInt("wagon_id"));
        m.setWagonNumber(rs.getString("wagon_number"));
        m.setWagonType(rs.getString("wagon_type"));
        m.setSourceStationId(rs.getInt("source_station_id"));
        m.setSourceStationCode(rs.getString("src_code"));
        m.setSourceStationName(rs.getString("src_name"));
        m.setDestinationStationId(rs.getInt("destination_station_id"));
        m.setDestinationStationCode(rs.getString("dest_code"));
        m.setDestinationStationName(rs.getString("dest_name"));
        m.setArrivalTime(rs.getTimestamp("arrival_time"));
        m.setDepartureTime(rs.getTimestamp("departure_time"));
        m.setStatus(rs.getString("status"));
        int operatorId = rs.getInt("operator_id");
        if (rs.wasNull()) {
            m.setOperatorId(null);
        } else {
            m.setOperatorId(operatorId);
        }
        m.setOperatorName(rs.getString("operator_name"));
        m.setRemarks(rs.getString("remarks"));
        m.setCreatedAt(rs.getTimestamp("created_at"));
        return m;
    }
}
