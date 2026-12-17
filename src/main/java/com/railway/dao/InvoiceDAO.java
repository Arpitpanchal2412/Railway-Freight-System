package com.railway.dao;

import com.railway.model.Invoice;
import com.railway.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InvoiceDAO {
    private static final Logger logger = LoggerFactory.getLogger(InvoiceDAO.class);

    private static final String BASE_SELECT = 
            "SELECT i.*, c.wagon_id, c.station_id, c.arrival_time, c.departure_time, " +
            "c.actual_hours, c.permitted_free_hours, c.chargeable_hours, c.hourly_rate, " +
            "w.wagon_number, w.wagon_type, s.station_code, s.station_name, " +
            "u.full_name AS generated_by_name " +
            "FROM invoices i " +
            "JOIN demurrage_charges c ON i.charge_id = c.charge_id " +
            "JOIN wagons w ON c.wagon_id = w.wagon_id " +
            "JOIN stations s ON c.station_id = s.station_id " +
            "LEFT JOIN users u ON i.generated_by = u.user_id ";

    public Invoice findById(int invoiceId) {
        String sql = BASE_SELECT + "WHERE i.invoice_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInvoice(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding invoice by ID {}: {}", invoiceId, e.getMessage(), e);
        }
        return null;
    }

    public Invoice findByInvoiceNumber(String invoiceNumber) {
        String sql = BASE_SELECT + "WHERE UPPER(i.invoice_number) = UPPER(?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoiceNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInvoice(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding invoice by number {}: {}", invoiceNumber, e.getMessage(), e);
        }
        return null;
    }

    public Invoice findByChargeId(int chargeId) {
        String sql = BASE_SELECT + "WHERE i.charge_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, chargeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInvoice(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding invoice by charge ID {}: {}", chargeId, e.getMessage(), e);
        }
        return null;
    }

    public List<Invoice> findAll() {
        List<Invoice> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY i.invoice_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToInvoice(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all invoices: {}", e.getMessage(), e);
        }
        return list;
    }

    public List<Invoice> findByPaymentStatus(String paymentStatus) {
        List<Invoice> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE i.payment_status = ? ORDER BY i.invoice_id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentStatus);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToInvoice(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding invoices by payment status {}: {}", paymentStatus, e.getMessage(), e);
        }
        return list;
    }

    public boolean create(Invoice invoice) {
        String sql = "INSERT INTO invoices (invoice_number, charge_id, customer_name, customer_gst, demurrage_amount, tax_rate, tax_amount, total_amount, invoice_date, payment_status, generated_by, pdf_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, invoice.getInvoiceNumber());
            ps.setInt(2, invoice.getChargeId());
            ps.setString(3, invoice.getCustomerName());
            ps.setString(4, invoice.getCustomerGst());
            ps.setBigDecimal(5, invoice.getDemurrageAmount());
            ps.setBigDecimal(6, invoice.getTaxRate());
            ps.setBigDecimal(7, invoice.getTaxAmount());
            ps.setBigDecimal(8, invoice.getTotalAmount());
            ps.setTimestamp(9, invoice.getInvoiceDate());
            ps.setString(10, invoice.getPaymentStatus());
            if (invoice.getGeneratedBy() != null && invoice.getGeneratedBy() > 0) {
                ps.setInt(11, invoice.getGeneratedBy());
            } else {
                ps.setNull(11, Types.INTEGER);
            }
            ps.setString(12, invoice.getPdfPath());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        invoice.setInvoiceId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating invoice: {}", e.getMessage(), e);
        }
        return false;
    }

    public boolean updatePaymentStatus(int invoiceId, String status) {
        String sql = "UPDATE invoices SET payment_status = ? WHERE invoice_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, invoiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating payment status for invoice ID {}: {}", invoiceId, e.getMessage(), e);
        }
        return false;
    }

    public boolean updatePdfPath(int invoiceId, String pdfPath) {
        String sql = "UPDATE invoices SET pdf_path = ? WHERE invoice_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pdfPath);
            ps.setInt(2, invoiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating PDF path for invoice ID {}: {}", invoiceId, e.getMessage(), e);
        }
        return false;
    }

    public int countPendingInvoices() {
        String sql = "SELECT COUNT(*) FROM invoices WHERE payment_status = 'PENDING'";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting pending invoices: {}", e.getMessage(), e);
        }
        return 0;
    }

    public BigDecimal getTotalPendingAmount() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM invoices WHERE payment_status = 'PENDING'";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            logger.error("Error calculating total pending amount: {}", e.getMessage(), e);
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal getTotalPaidAmount() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM invoices WHERE payment_status = 'PAID'";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            logger.error("Error calculating total paid amount: {}", e.getMessage(), e);
        }
        return BigDecimal.ZERO;
    }

    public Map<String, BigDecimal> getMonthlyRevenueMap() {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(invoice_date, '%b %Y') AS month_label, SUM(total_amount) AS revenue " +
                     "FROM invoices GROUP BY YEAR(invoice_date), MONTH(invoice_date), DATE_FORMAT(invoice_date, '%b %Y') " +
                     "ORDER BY YEAR(invoice_date) ASC, MONTH(invoice_date) ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("month_label"), rs.getBigDecimal("revenue"));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving monthly revenue distribution: {}", e.getMessage(), e);
        }
        return map;
    }

    public String generateNextInvoiceNumber() {
        int year = LocalDate.now().getYear();
        String prefix = "INV-" + year + "-";
        String sql = "SELECT invoice_number FROM invoices WHERE invoice_number LIKE ? ORDER BY invoice_id DESC LIMIT 1";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastNumber = rs.getString("invoice_number");
                    String seqStr = lastNumber.substring(prefix.length());
                    int nextSeq = Integer.parseInt(seqStr) + 1;
                    return String.format("%s%04d", prefix, nextSeq);
                }
            }
        } catch (Exception e) {
            logger.error("Error generating next invoice number: {}", e.getMessage(), e);
        }
        return prefix + "0001";
    }

    private Invoice mapResultSetToInvoice(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice();
        inv.setInvoiceId(rs.getInt("invoice_id"));
        inv.setInvoiceNumber(rs.getString("invoice_number"));
        inv.setChargeId(rs.getInt("charge_id"));
        inv.setCustomerName(rs.getString("customer_name"));
        inv.setCustomerGst(rs.getString("customer_gst"));
        inv.setDemurrageAmount(rs.getBigDecimal("demurrage_amount"));
        inv.setTaxRate(rs.getBigDecimal("tax_rate"));
        inv.setTaxAmount(rs.getBigDecimal("tax_amount"));
        inv.setTotalAmount(rs.getBigDecimal("total_amount"));
        inv.setInvoiceDate(rs.getTimestamp("invoice_date"));
        inv.setPaymentStatus(rs.getString("payment_status"));
        int genBy = rs.getInt("generated_by");
        if (rs.wasNull()) {
            inv.setGeneratedBy(null);
        } else {
            inv.setGeneratedBy(genBy);
        }
        inv.setGeneratedByName(rs.getString("generated_by_name"));
        inv.setPdfPath(rs.getString("pdf_path"));
        inv.setCreatedAt(rs.getTimestamp("created_at"));

        // Demurrage calculation detail enrichment
        inv.setWagonNumber(rs.getString("wagon_number"));
        inv.setWagonType(rs.getString("wagon_type"));
        inv.setStationCode(rs.getString("station_code"));
        inv.setStationName(rs.getString("station_name"));
        inv.setArrivalTime(rs.getTimestamp("arrival_time"));
        inv.setDepartureTime(rs.getTimestamp("departure_time"));
        inv.setActualHours(rs.getBigDecimal("actual_hours"));
        inv.setPermittedFreeHours(rs.getBigDecimal("permitted_free_hours"));
        inv.setChargeableHours(rs.getBigDecimal("chargeable_hours"));
        inv.setHourlyRate(rs.getBigDecimal("hourly_rate"));
        return inv;
    }
}
