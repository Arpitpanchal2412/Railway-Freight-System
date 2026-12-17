package com.railway.controller.admin;

import com.railway.dao.StationDAO;
import com.railway.model.Station;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * Controller managing Railway Station CRUD operations.
 */
@WebServlet(name = "StationServlet", urlPatterns = {"/admin/stations", "/admin/stations/*"})
public class StationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(StationServlet.class);

    private StationDAO stationDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.stationDAO = new StationDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        if (pathInfo != null && pathInfo.equals("/delete")) {
            handleDelete(request, response);
            return;
        }

        List<Station> stations = stationDAO.findAll();
        request.setAttribute("stations", stations);
        request.setAttribute("activeMenu", "stations");
        request.getRequestDispatcher("/WEB-INF/views/station/stations.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("add".equalsIgnoreCase(action)) {
            handleAdd(request, response);
        } else if ("update".equalsIgnoreCase(action)) {
            handleUpdate(request, response);
        } else if ("delete".equalsIgnoreCase(action)) {
            handleDelete(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/stations");
        }
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String code = request.getParameter("stationCode");
        String name = request.getParameter("stationName");
        String location = request.getParameter("location");
        String division = request.getParameter("division");
        String zone = request.getParameter("zone");

        if (code == null || code.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "Station Code and Station Name are required.");
            response.sendRedirect(request.getContextPath() + "/admin/stations");
            return;
        }

        code = code.trim().toUpperCase();

        if (stationDAO.isCodeTaken(code, 0)) {
            request.getSession().setAttribute("errorMessage", "Station code '" + code + "' already exists.");
            response.sendRedirect(request.getContextPath() + "/admin/stations");
            return;
        }

        Station station = new Station(code, name.trim(), location != null ? location.trim() : "", 
                                      division != null ? division.trim() : "", 
                                      zone != null ? zone.trim() : "");

        boolean success = stationDAO.create(station);
        if (success) {
            request.getSession().setAttribute("successMessage", "Station '" + code + " - " + name + "' registered successfully.");
        } else {
            request.getSession().setAttribute("errorMessage", "Failed to register station in database.");
        }

        response.sendRedirect(request.getContextPath() + "/admin/stations");
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            int stationId = Integer.parseInt(request.getParameter("stationId"));
            String code = request.getParameter("stationCode");
            String name = request.getParameter("stationName");
            String location = request.getParameter("location");
            String division = request.getParameter("division");
            String zone = request.getParameter("zone");

            if (code == null || code.trim().isEmpty() || name == null || name.trim().isEmpty()) {
                request.getSession().setAttribute("errorMessage", "Station Code and Name cannot be empty.");
                response.sendRedirect(request.getContextPath() + "/admin/stations");
                return;
            }

            code = code.trim().toUpperCase();

            if (stationDAO.isCodeTaken(code, stationId)) {
                request.getSession().setAttribute("errorMessage", "Station code '" + code + "' is already in use by another station.");
                response.sendRedirect(request.getContextPath() + "/admin/stations");
                return;
            }

            Station station = stationDAO.findById(stationId);
            if (station == null) {
                request.getSession().setAttribute("errorMessage", "Station not found.");
                response.sendRedirect(request.getContextPath() + "/admin/stations");
                return;
            }

            station.setStationCode(code);
            station.setStationName(name.trim());
            station.setLocation(location != null ? location.trim() : "");
            station.setDivision(division != null ? division.trim() : "");
            station.setZone(zone != null ? zone.trim() : "");

            boolean success = stationDAO.update(station);
            if (success) {
                request.getSession().setAttribute("successMessage", "Station '" + code + "' updated successfully.");
            } else {
                request.getSession().setAttribute("errorMessage", "Failed to update station.");
            }

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "Invalid Station ID format.");
        }

        response.sendRedirect(request.getContextPath() + "/admin/stations");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        try {
            int stationId = Integer.parseInt(request.getParameter("id") != null ? 
                    request.getParameter("id") : request.getParameter("stationId"));

            boolean success = stationDAO.delete(stationId);
            if (success) {
                request.getSession().setAttribute("successMessage", "Station deleted successfully.");
            } else {
                request.getSession().setAttribute("errorMessage", "Cannot delete station. It may be referenced by wagons or movements.");
            }
        } catch (Exception e) {
            logger.error("Error deleting station: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Error deleting station: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/stations");
    }
}
