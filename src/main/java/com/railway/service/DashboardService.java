package com.railway.service;

import com.google.gson.Gson;
import com.railway.dao.*;
import com.railway.model.Invoice;
import com.railway.model.Movement;
import com.railway.util.DBConnectionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * Service to aggregate live operational and financial statistics for Admin and Operator dashboards.
 */
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);

    private final WagonDAO wagonDAO;
    private final StationDAO stationDAO;
    private final MovementDAO movementDAO;
    private final DemurrageChargeDAO demurrageChargeDAO;
    private final InvoiceDAO invoiceDAO;
    private final UserDAO userDAO;
    private final Gson gson;

    public DashboardService() {
        this.wagonDAO = new WagonDAO();
        this.stationDAO = new StationDAO();
        this.movementDAO = new MovementDAO();
        this.demurrageChargeDAO = new DemurrageChargeDAO();
        this.invoiceDAO = new InvoiceDAO();
        this.userDAO = new UserDAO();
        this.gson = new Gson();
    }

    /**
     * DTO containing all key operational metrics and chart series for Admin Dashboard.
     */
    public static class AdminDashboardData {
        public int totalWagons;
        public int wagonsAtStation;
        public int wagonsInTransit;
        public int wagonsAvailable;
        public int wagonsExceedingFreeTime;
        public int totalStations;
        public int totalUsers;
        public BigDecimal totalDemurrageRevenue;
        public BigDecimal totalPendingAmount;
        public BigDecimal totalPaidAmount;
        public int pendingInvoicesCount;
        public List<Movement> recentMovements;
        public List<Invoice> recentInvoices;
        public List<ExceededDwellWagon> exceedingWagonsList;
        public String statusChartJson;
        public String revenueChartJson;
        public String typeChartJson;

        public int getTotalWagons() {
    return totalWagons;
}

public int getWagonsAtStation() {
    return wagonsAtStation;
}

public int getWagonsInTransit() {
    return wagonsInTransit;
}

public int getWagonsAvailable() {
    return wagonsAvailable;
}

public int getWagonsExceedingFreeTime() {
    return wagonsExceedingFreeTime;
}

public int getTotalStations() {
    return totalStations;
}

public int getTotalUsers() {
    return totalUsers;
}

public BigDecimal getTotalDemurrageRevenue() {
    return totalDemurrageRevenue;
}

public BigDecimal getTotalPendingAmount() {
    return totalPendingAmount;
}

public BigDecimal getTotalPaidAmount() {
    return totalPaidAmount;
}

public int getPendingInvoicesCount() {
    return pendingInvoicesCount;
}

public List<Movement> getRecentMovements() {
    return recentMovements;
}

public List<Invoice> getRecentInvoices() {
    return recentInvoices;
}

public List<ExceededDwellWagon> getExceedingWagonsList() {
    return exceedingWagonsList;
}

public String getStatusChartJson() {
    return statusChartJson;
}

public String getRevenueChartJson() {
    return revenueChartJson;
}

public String getTypeChartJson() {
    return typeChartJson;
}
    }

    /**
     * DTO representing a wagon currently dwelling at a station past its permitted free hours.
     */
    public static class ExceededDwellWagon {
        public int movementId;
        public int wagonId;
        public String wagonNumber;
        public String wagonType;
        public String stationCode;
        public String stationName;
        public String arrivalTime;
        public double dwellHours;
        public double freeHours;
        public double excessHours;
        public BigDecimal hourlyRate;
        public BigDecimal estimatedDemurrage;
    }

    /**
     * Aggregates complete analytics for Administrator view.
     */
    public AdminDashboardData getAdminDashboardData() {
        AdminDashboardData data = new AdminDashboardData();

        data.totalWagons = wagonDAO.countTotal();
        data.wagonsAtStation = wagonDAO.countByStatus("At Station") + 
                               wagonDAO.countByStatus("Under Loading") + 
                               wagonDAO.countByStatus("Under Unloading");
        data.wagonsInTransit = wagonDAO.countByStatus("In Transit");
        data.wagonsAvailable = wagonDAO.countByStatus("Available");
        data.totalStations = stationDAO.countTotal();
        data.totalUsers = userDAO.countTotal();

        data.totalDemurrageRevenue = demurrageChargeDAO.getTotalDemurrageRevenue();
        data.totalPendingAmount = invoiceDAO.getTotalPendingAmount();
        data.totalPaidAmount = invoiceDAO.getTotalPaidAmount();
        data.pendingInvoicesCount = invoiceDAO.countPendingInvoices();

        data.recentMovements = movementDAO.findRecent(8);
        data.recentInvoices = invoiceDAO.findAll().stream().limit(6).toList();

        // Active exceeding free time calculation
        data.exceedingWagonsList = getWagonsExceedingFreeTime();
        data.wagonsExceedingFreeTime = data.exceedingWagonsList.size();

        // Chart data serialization
        Map<String, Integer> statusDist = wagonDAO.getStatusDistribution();
        data.statusChartJson = gson.toJson(statusDist);

        Map<String, Integer> typeDist = wagonDAO.getTypeDistribution();
        data.typeChartJson = gson.toJson(typeDist);

        Map<String, BigDecimal> monthlyRev = invoiceDAO.getMonthlyRevenueMap();
        data.revenueChartJson = gson.toJson(monthlyRev);

        return data;
    }

    /**
     * Aggregates operational overview tailored for station freight operators.
     */
    public Map<String, Object> getOperatorDashboardData(int operatorId) {
        Map<String, Object> data = new HashMap<>();

        data.put("totalWagons", wagonDAO.countTotal());
        data.put("wagonsAtStation", wagonDAO.countByStatus("At Station") + 
                                    wagonDAO.countByStatus("Under Loading") + 
                                    wagonDAO.countByStatus("Under Unloading"));
        data.put("wagonsInTransit", wagonDAO.countByStatus("In Transit"));
        
        List<ExceededDwellWagon> exceeding = getWagonsExceedingFreeTime();
        data.put("wagonsExceedingFreeTime", exceeding.size());
        data.put("exceedingWagonsList", exceeding);

        // Active wagons currently arrived at stations awaiting departure
        List<Movement> dwellingMovements = movementDAO.findActiveAtStation();
        data.put("dwellingMovements", dwellingMovements);

        // Recent movements
        data.put("recentMovements", movementDAO.findRecent(6));

        // Pending invoices
        data.put("pendingInvoices", invoiceDAO.findByPaymentStatus("PENDING"));

        return data;
    }

    /**
     * Calculates all active movements that currently exceed permitted free hours.
     */
    public List<ExceededDwellWagon> getWagonsExceedingFreeTime() {
        List<ExceededDwellWagon> list = new ArrayList<>();
        String sql = "SELECT m.movement_id, m.wagon_id, m.arrival_time, " +
                     "w.wagon_number, w.wagon_type, s.station_code, s.station_name, " +
                     "COALESCE(r.free_hours, 8.00) AS free_hours, " +
                     "COALESCE(r.hourly_rate, 150.00) AS hourly_rate, " +
                     "TIMESTAMPDIFF(MINUTE, m.arrival_time, NOW()) / 60.0 AS actual_hours " +
                     "FROM movements m " +
                     "JOIN wagons w ON m.wagon_id = w.wagon_id " +
                     "JOIN stations s ON m.destination_station_id = s.station_id " +
                     "LEFT JOIN demurrage_rates r ON w.wagon_type = r.wagon_type " +
                     "WHERE m.status = 'ARRIVED' AND m.departure_time IS NULL " +
                     "HAVING actual_hours > free_hours " +
                     "ORDER BY (actual_hours - free_hours) DESC";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ExceededDwellWagon item = new ExceededDwellWagon();
                item.movementId = rs.getInt("movement_id");
                item.wagonId = rs.getInt("wagon_id");
                item.wagonNumber = rs.getString("wagon_number");
                item.wagonType = rs.getString("wagon_type");
                item.stationCode = rs.getString("station_code");
                item.stationName = rs.getString("station_name");
                item.arrivalTime = rs.getString("arrival_time");
                
                double actHrs = rs.getDouble("actual_hours");
                double freeHrs = rs.getDouble("free_hours");
                double excess = Math.max(0.0, actHrs - freeHrs);
                BigDecimal rate = rs.getBigDecimal("hourly_rate");

                item.dwellHours = Math.round(actHrs * 10.0) / 10.0;
                item.freeHours = freeHrs;
                item.excessHours = Math.round(excess * 10.0) / 10.0;
                item.hourlyRate = rate;
                item.estimatedDemurrage = rate.multiply(BigDecimal.valueOf(item.excessHours)).setScale(2, RoundingMode.HALF_UP);

                list.add(item);
            }
        } catch (SQLException e) {
            logger.error("Error retrieving wagons exceeding free time: {}", e.getMessage(), e);
        }

        return list;
    }
}
