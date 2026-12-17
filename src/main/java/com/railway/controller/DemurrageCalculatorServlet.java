package com.railway.controller;

import com.railway.dao.InvoiceDAO;
import com.railway.model.DemurrageCharge;
import com.railway.model.DemurrageRate;
import com.railway.service.DemurrageService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controller serving the Demurrage Calculator tool and Demurrage Charges Breakdown.
 */
@WebServlet(name = "DemurrageCalculatorServlet", urlPatterns = {"/operator/demurrage", "/demurrage/calculate", "/demurrage/charges"})
public class DemurrageCalculatorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(DemurrageCalculatorServlet.class);

    private DemurrageService demurrageService;
    private InvoiceDAO invoiceDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.demurrageService = new DemurrageService();
        this.invoiceDAO = new InvoiceDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        List<DemurrageRate> rates = demurrageService.getAllRates();
        List<DemurrageCharge> charges = demurrageService.getAllCharges();

        // Identify which charges already have an invoice generated
        Set<Integer> billedChargeIds = new HashSet<>();
        invoiceDAO.findAll().forEach(inv -> billedChargeIds.add(inv.getChargeId()));

        request.setAttribute("rates", rates);
        request.setAttribute("charges", charges);
        request.setAttribute("billedChargeIds", billedChargeIds);
        request.setAttribute("activeMenu", "demurrage");

        // Defaults for calculator form
        request.setAttribute("defaultArrival", LocalDateTime.now().minusHours(18).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        request.setAttribute("defaultDeparture", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));

        request.getRequestDispatcher("/WEB-INF/views/demurrage/calculator.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        try {
            String wagonType = request.getParameter("wagonType");
            String arrivalStr = request.getParameter("arrivalTime");
            String departureStr = request.getParameter("departureTime");

            if (arrivalStr == null || departureStr == null || wagonType == null) {
                request.setAttribute("calcError", "All calculator fields are required.");
                doGet(request, response);
                return;
            }

            LocalDateTime arrival = LocalDateTime.parse(arrivalStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            LocalDateTime departure = LocalDateTime.parse(departureStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);

            if (departure.isBefore(arrival)) {
                request.setAttribute("calcError", "Departure time cannot be earlier than arrival time.");
                doGet(request, response);
                return;
            }

            DemurrageService.DemurrageBreakdown breakdown = demurrageService.calculate(arrival, departure, wagonType);
            request.setAttribute("breakdown", breakdown);
            request.setAttribute("selectedWagonType", wagonType);
            request.setAttribute("selectedArrival", arrivalStr);
            request.setAttribute("selectedDeparture", departureStr);

        } catch (Exception e) {
            logger.error("Error in demurrage calculator: {}", e.getMessage(), e);
            request.setAttribute("calcError", "Error computing demurrage: " + e.getMessage());
        }

        doGet(request, response);
    }
}
