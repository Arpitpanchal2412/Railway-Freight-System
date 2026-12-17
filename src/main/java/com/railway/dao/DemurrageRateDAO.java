package com.railway.dao;

import com.railway.model.DemurrageRate;
import com.railway.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DemurrageRateDAO {
    private static final Logger logger = LoggerFactory.getLogger(DemurrageRateDAO.class);

    private static final String BASE_SELECT = 
            "SELECT r.*, u.full_name AS updated_by_name " +
            "FROM demurrage_rates r " +
            "LEFT JOIN users u ON r.updated_by = u.user_id ";

    public DemurrageRate findById(int rateId) {
        String sql = BASE_SELECT + "WHERE r.rate_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rateId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRate(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding demurrage rate by ID {}: {}", rateId, e.getMessage(), e);
        }
        return null;
    }

    public DemurrageRate findByWagonType(String wagonType) {
        String sql = BASE_SELECT + "WHERE r.wagon_type = ? AND r.is_active = TRUE";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, wagonType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRate(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding demurrage rate by wagon type {}: {}", wagonType, e.getMessage(), e);
        }
        return null;
    }

    public List<DemurrageRate> findAll() {
        List<DemurrageRate> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY r.wagon_type ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToRate(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all demurrage rates: {}", e.getMessage(), e);
        }
        return list;
    }

    public boolean create(DemurrageRate rate) {
        String sql = "INSERT INTO demurrage_rates (wagon_type, free_hours, hourly_rate, effective_date, is_active, updated_by) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, rate.getWagonType().trim());
            ps.setBigDecimal(2, rate.getFreeHours());
            ps.setBigDecimal(3, rate.getHourlyRate());
            ps.setDate(4, rate.getEffectiveDate());
            ps.setBoolean(5, rate.isActive());
            if (rate.getUpdatedBy() != null && rate.getUpdatedBy() > 0) {
                ps.setInt(6, rate.getUpdatedBy());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        rate.setRateId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating demurrage rate: {}", e.getMessage(), e);
        }
        return false;
    }

    public boolean update(DemurrageRate rate) {
        String sql = "UPDATE demurrage_rates SET free_hours = ?, hourly_rate = ?, effective_date = ?, is_active = ?, updated_by = ? WHERE rate_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, rate.getFreeHours());
            ps.setBigDecimal(2, rate.getHourlyRate());
            ps.setDate(3, rate.getEffectiveDate());
            ps.setBoolean(4, rate.isActive());
            if (rate.getUpdatedBy() != null && rate.getUpdatedBy() > 0) {
                ps.setInt(5, rate.getUpdatedBy());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setInt(6, rate.getRateId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating demurrage rate ID {}: {}", rate.getRateId(), e.getMessage(), e);
        }
        return false;
    }

    public boolean delete(int rateId) {
        String sql = "DELETE FROM demurrage_rates WHERE rate_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rateId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting demurrage rate ID {}: {}", rateId, e.getMessage(), e);
        }
        return false;
    }

    private DemurrageRate mapResultSetToRate(ResultSet rs) throws SQLException {
        DemurrageRate rate = new DemurrageRate();
        rate.setRateId(rs.getInt("rate_id"));
        rate.setWagonType(rs.getString("wagon_type"));
        rate.setFreeHours(rs.getBigDecimal("free_hours"));
        rate.setHourlyRate(rs.getBigDecimal("hourly_rate"));
        rate.setEffectiveDate(rs.getDate("effective_date"));
        rate.setActive(rs.getBoolean("is_active"));
        int updatedBy = rs.getInt("updated_by");
        if (rs.wasNull()) {
            rate.setUpdatedBy(null);
        } else {
            rate.setUpdatedBy(updatedBy);
        }
        rate.setUpdatedByName(rs.getString("updated_by_name"));
        rate.setUpdatedAt(rs.getTimestamp("updated_at"));
        return rate;
    }
}
