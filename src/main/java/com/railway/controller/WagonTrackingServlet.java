package com.railway.controller;

import com.railway.dao.WagonDAO;
import com.railway.model.Wagon;
import com.railway.service.TrackingService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Controller serving the Wagon Tracking interface and live movement timeline.
 */
@WebServlet(name = "WagonTrackingServlet", urlPatterns = {"/wagons/track"})
public class WagonTrackingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private TrackingService trackingService;
    private WagonDAO wagonDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.trackingService = new TrackingService();
        this.wagonDAO = new WagonDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String wagonNumber = request.getParameter("wagonNumber");
        List<Wagon> allWagons = wagonDAO.findAll();
        request.setAttribute("wagonsList", allWagons);

        if (wagonNumber != null && !wagonNumber.trim().isEmpty()) {
            TrackingService.WagonTrackingReport report = trackingService.getWagonTrackingProfile(wagonNumber.trim());
            if (report != null) {
                request.setAttribute("report", report);
                request.setAttribute("searchedNumber", wagonNumber.trim());
            } else {
                request.setAttribute("errorMessage", "No wagon found matching identifier '" + wagonNumber + "'.");
            }
        }

        request.setAttribute("activeMenu", "tracking");
        request.getRequestDispatcher("/WEB-INF/views/wagon/tracking.jsp").forward(request, response);
    }
}
