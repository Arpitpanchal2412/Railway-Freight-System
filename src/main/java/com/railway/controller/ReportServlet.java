package com.railway.controller;

import com.railway.dao.DemurrageChargeDAO;
import com.railway.dao.InvoiceDAO;
import com.railway.dao.MovementDAO;
import com.railway.dao.StationDAO;
import com.railway.dao.WagonDAO;
import com.railway.model.DemurrageCharge;
import com.railway.model.Invoice;
import com.railway.model.Movement;
import com.railway.model.Station;
import com.railway.model.Wagon;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller handling enterprise analytical reporting, operational KPIs,
 * movement logs, station distribution, demurrage recovery, and pending invoice aging.
 */
@WebServlet("/reports")
public class ReportServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(ReportServlet.class);

    private MovementDAO movementDAO;
    private StationDAO stationDAO;
    private WagonDAO wagonDAO;
    private InvoiceDAO invoiceDAO;
    private DemurrageChargeDAO demurrageChargeDAO;

    @Override
    public void init() throws ServletException {
        this.movementDAO = new MovementDAO();
        this.stationDAO = new StationDAO();
        this.wagonDAO = new WagonDAO();
        this.invoiceDAO = new InvoiceDAO();
        this.demurrageChargeDAO = new DemurrageChargeDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String tab = request.getParameter("tab");
        if (tab == null || tab.trim().isEmpty()) {
            tab = "movements";
        }

        List<Station> allStations = stationDAO.findAll();
        request.setAttribute("stations", allStations);
        request.setAttribute("activeTab", tab);
        request.setAttribute("activeMenu", "reports");

        switch (tab.toLowerCase()) {
            case "station_wagons":
                loadStationWagonReport(request);
                break;
            case "demurrage":
                loadDemurrageReport(request);
                break;
            case "pending_invoices":
                loadPendingInvoicesReport(request);
                break;
            case "movements":
            default:
                loadMovementReport(request);
                break;
        }

        request.getRequestDispatcher("/WEB-INF/views/reports/reports.jsp").forward(request, response);
    }

    private void loadMovementReport(HttpServletRequest request) {
        String statusFilter = request.getParameter("status");
        String stationParam = request.getParameter("stationId");

        List<Movement> list = movementDAO.findAll();

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
            list = list.stream()
                    .filter(m -> statusFilter.equalsIgnoreCase(m.getStatus()))
                    .collect(Collectors.toList());
        }

        if (stationParam != null && !stationParam.trim().isEmpty()) {
            try {
                int stnId = Integer.parseInt(stationParam.trim());
                list = list.stream()
                        .filter(m -> m.getSourceStationId() == stnId || m.getDestinationStationId() == stnId)
                        .collect(Collectors.toList());
            } catch (NumberFormatException ignored) {}
        }

        request.setAttribute("movementList", list);
        request.setAttribute("selectedStatus", statusFilter);
        request.setAttribute("selectedStation", stationParam);
    }

    private void loadStationWagonReport(HttpServletRequest request) {
        List<Station> stations = stationDAO.findAll();
        List<Wagon> wagons = wagonDAO.findAll();

        Map<Integer, List<Wagon>> wagonsByStation = new HashMap<>();
        for (Wagon w : wagons) {
            if (w.getCurrentStationId() != null) {
                wagonsByStation.computeIfAbsent(w.getCurrentStationId(), k -> new ArrayList<>()).add(w);
            }
        }

        List<Map<String, Object>> stationStats = new ArrayList<>();
        List<String> chartLabels = new ArrayList<>();
        List<Integer> chartCounts = new ArrayList<>();

        for (Station s : stations) {
            List<Wagon> stnWagons = wagonsByStation.getOrDefault(s.getStationId(), new ArrayList<>());
            Map<String, Object> stat = new HashMap<>();
            stat.put("station", s);
            stat.put("totalWagons", stnWagons.size());

            long atStation = stnWagons.stream().filter(w -> "At Station".equalsIgnoreCase(w.getStatus())).count();
            long underLoading = stnWagons.stream().filter(w -> "Under Loading".equalsIgnoreCase(w.getStatus())).count();
            long underUnloading = stnWagons.stream().filter(w -> "Under Unloading".equalsIgnoreCase(w.getStatus())).count();

            stat.put("atStation", atStation);
            stat.put("underLoading", underLoading);
            stat.put("underUnloading", underUnloading);
            stationStats.add(stat);

            chartLabels.add(s.getStationCode());
            chartCounts.add(stnWagons.size());
        }

        long inTransitCount = wagons.stream().filter(w -> "In Transit".equalsIgnoreCase(w.getStatus())).count();

        request.setAttribute("stationStats", stationStats);
        request.setAttribute("inTransitCount", inTransitCount);
        request.setAttribute("chartLabels", chartLabels);
        request.setAttribute("chartCounts", chartCounts);
    }

    private void loadDemurrageReport(HttpServletRequest request) {
        List<DemurrageCharge> charges = demurrageChargeDAO.findAll();
        BigDecimal totalDemurrage = BigDecimal.ZERO;
        BigDecimal totalChargeableHours = BigDecimal.ZERO;

        for (DemurrageCharge c : charges) {
            if (c.getDemurrageAmount() != null) {
                totalDemurrage = totalDemurrage.add(c.getDemurrageAmount());
            }
            if (c.getChargeableHours() != null) {
                totalChargeableHours = totalChargeableHours.add(c.getChargeableHours());
            }
        }

        request.setAttribute("demurrageCharges", charges);
        request.setAttribute("totalDemurrage", totalDemurrage);
        request.setAttribute("totalChargeableHours", totalChargeableHours);
        request.setAttribute("totalChargesCount", charges.size());
    }

    private void loadPendingInvoicesReport(HttpServletRequest request) {
        List<Invoice> pendingInvoices = invoiceDAO.findByPaymentStatus("PENDING");
        BigDecimal totalPending = invoiceDAO.getTotalPendingAmount();

        request.setAttribute("pendingInvoices", pendingInvoices);
        request.setAttribute("totalPending", totalPending);
        request.setAttribute("pendingCount", pendingInvoices.size());
    }
}
