package com.railway.controller.operator;

import com.railway.dao.MovementDAO;
import com.railway.model.DemurrageCharge;
import com.railway.model.Movement;
import com.railway.model.User;
import com.railway.service.TrackingService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for recording Wagon Departures from station yards,
 * verifying arrival prerequisites, and triggering automated demurrage calculation.
 */
@WebServlet(name = "DepartureServlet", urlPatterns = {"/operator/departures"})
public class DepartureServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(DepartureServlet.class);

    private TrackingService trackingService;
    private MovementDAO movementDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.trackingService = new TrackingService();
        this.movementDAO = new MovementDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        List<Movement> activeDwellingMovements = movementDAO.findActiveAtStation();
        request.setAttribute("dwellingMovements", activeDwellingMovements);

        String selectedMovementId = request.getParameter("movementId");
        if (selectedMovementId != null && !selectedMovementId.trim().isEmpty()) {
            try {
                int mId = Integer.parseInt(selectedMovementId);
                Movement selected = movementDAO.findById(mId);
                request.setAttribute("selectedMovement", selected);
            } catch (NumberFormatException ignored) {
            }
        }

        request.setAttribute("nowDateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        request.setAttribute("activeMenu", "departures");

        request.getRequestDispatcher("/WEB-INF/views/operator/departures.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        int operatorId = (user != null) ? user.getUserId() : 1;

        try {
            int movementId = Integer.parseInt(request.getParameter("movementId"));
            String departureTimeStr = request.getParameter("departureTime");
            String remarks = request.getParameter("remarks");

            Timestamp departureTimestamp;
            if (departureTimeStr != null && !departureTimeStr.trim().isEmpty()) {
                LocalDateTime ldt = LocalDateTime.parse(departureTimeStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                departureTimestamp = Timestamp.valueOf(ldt);
            } else {
                departureTimestamp = Timestamp.valueOf(LocalDateTime.now());
            }

            // Record departure through tracking service with strict arrival prerequisite check
            DemurrageCharge charge = trackingService.recordDeparture(movementId, departureTimestamp, operatorId, remarks);

            if (charge.getDemurrageAmount().compareTo(BigDecimal.ZERO) > 0) {
                request.getSession().setAttribute("successMessage", 
                        String.format("Departure logged successfully! Demurrage Incurred: ₹%.2f (Chargeable Hours: %.2f hrs). Charge #%d generated.", 
                                charge.getDemurrageAmount(), charge.getChargeableHours().doubleValue(), charge.getChargeId()));
                request.getSession().setAttribute("generatedChargeId", charge.getChargeId());
            } else {
                request.getSession().setAttribute("successMessage", 
                        String.format("Departure logged successfully! Wagon departed within permitted free time (%.2f hrs). Zero demurrage fee applied.", 
                                charge.getPermittedFreeHours().doubleValue()));
            }

        } catch (IllegalStateException | IllegalArgumentException e) {
            logger.warn("Departure validation error: {}", e.getMessage());
            request.getSession().setAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            logger.error("Error processing departure: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Error recording departure: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/operator/departures");
    }
}
