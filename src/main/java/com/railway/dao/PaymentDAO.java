package com.railway.dao;

import com.railway.model.Payment;
import com.railway.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    private static final Logger logger = LoggerFactory.getLogger(PaymentDAO.class);

    private static final String BASE_SELECT = 
            "SELECT p.*, i.invoice_number, u.full_name AS recorded_by_name " +
            "FROM payments p " +
            "JOIN invoices i ON p.invoice_id = i.invoice_id " +
            "LEFT JOIN users u ON p.recorded_by = u.user_id ";

    public Payment findById(int paymentId) {
        String sql = BASE_SELECT + "WHERE p.payment_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding payment by ID {}: {}", paymentId, e.getMessage(), e);
        }
        return null;
    }

    public List<Payment> findByInvoiceId(int invoiceId) {
        List<Payment> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE p.invoice_id = ? ORDER BY p.payment_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPayment(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding payments for invoice ID {}: {}", invoiceId, e.getMessage(), e);
        }
        return list;
    }

    public List<Payment> findAll() {
        List<Payment> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY p.payment_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToPayment(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all payments: {}", e.getMessage(), e);
        }
        return list;
    }

    public boolean create(Payment payment) {
        String sql = "INSERT INTO payments (invoice_id, payment_date, amount_paid, payment_mode, transaction_reference, status, recorded_by, remarks) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getInvoiceId());
            ps.setTimestamp(2, payment.getPaymentDate());
            ps.setBigDecimal(3, payment.getAmountPaid());
            ps.setString(4, payment.getPaymentMode());
            ps.setString(5, payment.getTransactionReference().trim());
            ps.setString(6, payment.getStatus());
            if (payment.getRecordedBy() != null && payment.getRecordedBy() > 0) {
                ps.setInt(7, payment.getRecordedBy());
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            ps.setString(8, payment.getRemarks());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        payment.setPaymentId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating payment: {}", e.getMessage(), e);
        }
        return false;
    }

    public boolean isReferenceTaken(String reference) {
        String sql = "SELECT COUNT(*) FROM payments WHERE UPPER(transaction_reference) = UPPER(?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking transaction reference uniqueness: {}", e.getMessage(), e);
        }
        return false;
    }

    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setPaymentId(rs.getInt("payment_id"));
        p.setInvoiceId(rs.getInt("invoice_id"));
        p.setInvoiceNumber(rs.getString("invoice_number"));
        p.setPaymentDate(rs.getTimestamp("payment_date"));
        p.setAmountPaid(rs.getBigDecimal("amount_paid"));
        p.setPaymentMode(rs.getString("payment_mode"));
        p.setTransactionReference(rs.getString("transaction_reference"));
        p.setStatus(rs.getString("status"));
        int recBy = rs.getInt("recorded_by");
        if (rs.wasNull()) {
            p.setRecordedBy(null);
        } else {
            p.setRecordedBy(recBy);
        }
        p.setRecordedByName(rs.getString("recorded_by_name"));
        p.setRemarks(rs.getString("remarks"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
