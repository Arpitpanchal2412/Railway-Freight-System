package com.railway.dao;

import com.railway.model.DemurrageCharge;
import com.railway.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DemurrageChargeDAO {
    private static final Logger logger = LoggerFactory.getLogger(DemurrageChargeDAO.class);

    private static final String BASE_SELECT = 
            "SELECT c.*, w.wagon_number, w.wagon_type, s.station_code, s.station_name, u.full_name AS calc_by_name " +
            "FROM demurrage_charges c " +
            "JOIN wagons w ON c.wagon_id = w.wagon_id " +
            "JOIN stations s ON c.station_id = s.station_id " +
            "LEFT JOIN users u ON c.calculated_by = u.user_id ";

    public DemurrageCharge findById(int chargeId) {
        String sql = BASE_SELECT + "WHERE c.charge_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, chargeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCharge(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding demurrage charge by ID {}: {}", chargeId, e.getMessage(), e);
        }
        return null;
    }

    public DemurrageCharge findByMovementId(int movementId) {
        String sql = BASE_SELECT + "WHERE c.movement_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movementId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCharge(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding demurrage charge for movement ID {}: {}", movementId, e.getMessage(), e);
        }
        return null;
    }

    public List<DemurrageCharge> findAll() {
        List<DemurrageCharge> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY c.charge_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToCharge(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all demurrage charges: {}", e.getMessage(), e);
        }
        return list;
    }

    public List<DemurrageCharge> findRecent(int limit) {
        List<DemurrageCharge> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY c.charge_id DESC LIMIT ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToCharge(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving recent demurrage charges: {}", e.getMessage(), e);
        }
        return list;
    }

    public List<DemurrageCharge> findUninvoiced() {
        List<DemurrageCharge> list = new ArrayList<>();
        String sql = "SELECT c.*, w.wagon_number, w.wagon_type, s.station_code, s.station_name, u.full_name AS calc_by_name " +
                "FROM demurrage_charges c " +
                "JOIN wagons w ON c.wagon_id = w.wagon_id " +
                "JOIN stations s ON c.station_id = s.station_id " +
                "LEFT JOIN users u ON c.calculated_by = u.user_id " +
                "LEFT JOIN invoices i ON c.charge_id = i.charge_id " +
                "WHERE i.invoice_id IS NULL AND c.demurrage_amount > 0 " +
                "ORDER BY c.charge_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToCharge(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving uninvoiced demurrage charges: {}", e.getMessage(), e);
        }
        return list;
    }

    public boolean create(DemurrageCharge charge) {
        String sql = "INSERT INTO demurrage_charges (movement_id, wagon_id, station_id, arrival_time, departure_time, actual_hours, permitted_free_hours, chargeable_hours, hourly_rate, demurrage_amount, calculated_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, charge.getMovementId());
            ps.setInt(2, charge.getWagonId());
            ps.setInt(3, charge.getStationId());
            ps.setTimestamp(4, charge.getArrivalTime());
            ps.setTimestamp(5, charge.getDepartureTime());
            ps.setBigDecimal(6, charge.getActualHours());
            ps.setBigDecimal(7, charge.getPermittedFreeHours());
            ps.setBigDecimal(8, charge.getChargeableHours());
            ps.setBigDecimal(9, charge.getHourlyRate());
            ps.setBigDecimal(10, charge.getDemurrageAmount());
            if (charge.getCalculatedBy() != null && charge.getCalculatedBy() > 0) {
                ps.setInt(11, charge.getCalculatedBy());
            } else {
                ps.setNull(11, Types.INTEGER);
            }

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        charge.setChargeId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating demurrage charge: {}", e.getMessage(), e);
        }
        return false;
    }

    public BigDecimal getTotalDemurrageRevenue() {
        String sql = "SELECT COALESCE(SUM(demurrage_amount), 0) FROM demurrage_charges";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            logger.error("Error calculating total demurrage revenue: {}", e.getMessage(), e);
        }
        return BigDecimal.ZERO;
    }

    private DemurrageCharge mapResultSetToCharge(ResultSet rs) throws SQLException {
        DemurrageCharge c = new DemurrageCharge();
        c.setChargeId(rs.getInt("charge_id"));
        c.setMovementId(rs.getInt("movement_id"));
        c.setWagonId(rs.getInt("wagon_id"));
        c.setWagonNumber(rs.getString("wagon_number"));
        c.setWagonType(rs.getString("wagon_type"));
        c.setStationId(rs.getInt("station_id"));
        c.setStationCode(rs.getString("station_code"));
        c.setStationName(rs.getString("station_name"));
        c.setArrivalTime(rs.getTimestamp("arrival_time"));
        c.setDepartureTime(rs.getTimestamp("departure_time"));
        c.setActualHours(rs.getBigDecimal("actual_hours"));
        c.setPermittedFreeHours(rs.getBigDecimal("permitted_free_hours"));
        c.setChargeableHours(rs.getBigDecimal("chargeable_hours"));
        c.setHourlyRate(rs.getBigDecimal("hourly_rate"));
        c.setDemurrageAmount(rs.getBigDecimal("demurrage_amount"));
        c.setCalculationTime(rs.getTimestamp("calculation_time"));
        int calcBy = rs.getInt("calculated_by");
        if (rs.wasNull()) {
            c.setCalculatedBy(null);
        } else {
            c.setCalculatedBy(calcBy);
        }
        c.setCalculatedByName(rs.getString("calc_by_name"));
        return c;
    }
}
