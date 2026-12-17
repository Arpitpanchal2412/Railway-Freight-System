package com.railway.controller.operator;

import com.railway.dao.MovementDAO;
import com.railway.dao.StationDAO;
import com.railway.dao.WagonDAO;
import com.railway.model.Movement;
import com.railway.model.Station;
import com.railway.model.User;
import com.railway.model.Wagon;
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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for registering Wagon Dispatches and Arrivals at Station Yards.
 */
@WebServlet(name = "ArrivalServlet", urlPatterns = {"/operator/arrivals"})
public class ArrivalServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(ArrivalServlet.class);

    private TrackingService trackingService;
    private MovementDAO movementDAO;
    private StationDAO stationDAO;
    private WagonDAO wagonDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.trackingService = new TrackingService();
        this.movementDAO = new MovementDAO();
        this.stationDAO = new StationDAO();
        this.wagonDAO = new WagonDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        List<Movement> inTransitMovements = movementDAO.findAll().stream()
                .filter(m -> "IN_TRANSIT".equalsIgnoreCase(m.getStatus()))
                .toList();

        List<Wagon> availableWagons = wagonDAO.findByStatus("Available");
        List<Station> stations = stationDAO.findAll();

        request.setAttribute("inTransitMovements", inTransitMovements);
        request.setAttribute("availableWagons", availableWagons);
        request.setAttribute("stations", stations);
        request.setAttribute("activeMenu", "arrivals");

        request.getRequestDispatcher("/WEB-INF/views/operator/arrivals.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        int operatorId = (user != null) ? user.getUserId() : 1;

        String action = request.getParameter("action");

        if ("dispatch".equalsIgnoreCase(action)) {
            handleDispatch(request, response, operatorId);
        } else if ("arrive".equalsIgnoreCase(action)) {
            handleArrive(request, response, operatorId);
        } else {
            response.sendRedirect(request.getContextPath() + "/operator/arrivals");
        }
    }

    private void handleDispatch(HttpServletRequest request, HttpServletResponse response, int operatorId) 
            throws IOException {
        
        try {
            int wagonId = Integer.parseInt(request.getParameter("wagonId"));
            int sourceStationId = Integer.parseInt(request.getParameter("sourceStationId"));
            int destinationStationId = Integer.parseInt(request.getParameter("destinationStationId"));
            String remarks = request.getParameter("remarks");

            if (sourceStationId == destinationStationId) {
                request.getSession().setAttribute("errorMessage", "Source and Destination station cannot be identical.");
                response.sendRedirect(request.getContextPath() + "/operator/arrivals");
                return;
            }

            boolean success = trackingService.dispatchWagon(wagonId, sourceStationId, destinationStationId, operatorId, remarks);
            if (success) {
                request.getSession().setAttribute("successMessage", "Wagon dispatched successfully onto track.");
            } else {
                request.getSession().setAttribute("errorMessage", "Failed to dispatch wagon. Verify that the wagon is not already in transit.");
            }

        } catch (Exception e) {
            logger.error("Error during dispatch: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Error dispatching wagon: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/operator/arrivals");
    }

    private void handleArrive(HttpServletRequest request, HttpServletResponse response, int operatorId) 
            throws IOException {
        
        try {
            int movementId = Integer.parseInt(request.getParameter("movementId"));
            String arrivalTimeStr = request.getParameter("arrivalTime");
            String status = request.getParameter("status");
            String remarks = request.getParameter("remarks");

            Timestamp arrivalTimestamp;
            if (arrivalTimeStr != null && !arrivalTimeStr.trim().isEmpty()) {
                LocalDateTime ldt = LocalDateTime.parse(arrivalTimeStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                arrivalTimestamp = Timestamp.valueOf(ldt);
            } else {
                arrivalTimestamp = Timestamp.valueOf(LocalDateTime.now());
            }

            boolean success = trackingService.recordArrival(movementId, arrivalTimestamp, status, operatorId, remarks);
            if (success) {
                request.getSession().setAttribute("successMessage", "Wagon arrival recorded successfully. Free dwell time clock started.");
            } else {
                request.getSession().setAttribute("errorMessage", "Failed to record arrival.");
            }

        } catch (Exception e) {
            logger.error("Error recording arrival: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Error recording arrival: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/operator/arrivals");
    }
}
