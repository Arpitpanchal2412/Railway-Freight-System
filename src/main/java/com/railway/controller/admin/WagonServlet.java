package com.railway.controller.admin;

import com.railway.dao.DemurrageRateDAO;
import com.railway.dao.StationDAO;
import com.railway.dao.WagonDAO;
import com.railway.model.DemurrageRate;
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
import java.util.List;

/**
 * Controller managing Wagon fleet inventory and lifecycle CRUD operations.
 */
@WebServlet(name = "WagonServlet", urlPatterns = {"/admin/wagons", "/admin/wagons/*"})
public class WagonServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(WagonServlet.class);

    private WagonDAO wagonDAO;
    private StationDAO stationDAO;
    private DemurrageRateDAO demurrageRateDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.wagonDAO = new WagonDAO();
        this.stationDAO = new StationDAO();
        this.demurrageRateDAO = new DemurrageRateDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo != null && pathInfo.equals("/delete")) {
            handleDelete(request, response);
            return;
        }

        String filterStatus = request.getParameter("status");
        String filterType = request.getParameter("type");

        List<Wagon> wagons;
        if (filterStatus != null && !filterStatus.trim().isEmpty() && !"ALL".equalsIgnoreCase(filterStatus)) {
            wagons = wagonDAO.findByStatus(filterStatus.trim());
        } else {
            wagons = wagonDAO.findAll();
        }

        if (filterType != null && !filterType.trim().isEmpty() && !"ALL".equalsIgnoreCase(filterType)) {
            wagons = wagons.stream()
                    .filter(w -> filterType.equalsIgnoreCase(w.getWagonType()))
                    .toList();
        }

        List<Station> stations = stationDAO.findAll();
        List<DemurrageRate> rates = demurrageRateDAO.findAll();

        request.setAttribute("wagons", wagons);
        request.setAttribute("stations", stations);
        request.setAttribute("demurrageRates", rates);
        request.setAttribute("selectedStatus", filterStatus != null ? filterStatus : "ALL");
        request.setAttribute("selectedType", filterType != null ? filterType : "ALL");
        request.setAttribute("activeMenu", "wagons");

        // Status counts for top summary bar
        request.setAttribute("totalCount", wagonDAO.countTotal());
        request.setAttribute("availableCount", wagonDAO.countByStatus("Available"));
        request.setAttribute("atStationCount", wagonDAO.countByStatus("At Station"));
        request.setAttribute("inTransitCount", wagonDAO.countByStatus("In Transit"));
        request.setAttribute("loadingCount", wagonDAO.countByStatus("Under Loading") + wagonDAO.countByStatus("Under Unloading"));

        request.getRequestDispatcher("/WEB-INF/views/wagon/wagons.jsp").forward(request, response);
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
            response.sendRedirect(request.getContextPath() + "/admin/wagons");
        }
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        String wagonNumber = request.getParameter("wagonNumber");
        String wagonType = request.getParameter("wagonType");
        String capacityStr = request.getParameter("capacityTonnes");
        String stationIdStr = request.getParameter("currentStationId");
        String status = request.getParameter("status");

        if (wagonNumber == null || wagonNumber.trim().isEmpty() || wagonType == null || capacityStr == null) {
            request.getSession().setAttribute("errorMessage", "Wagon Number, Type, and Capacity are required.");
            response.sendRedirect(request.getContextPath() + "/admin/wagons");
            return;
        }

        wagonNumber = wagonNumber.trim().toUpperCase();

        if (wagonDAO.isNumberTaken(wagonNumber, 0)) {
            request.getSession().setAttribute("errorMessage", "Duplicate Error: Wagon number '" + wagonNumber + "' already exists.");
            response.sendRedirect(request.getContextPath() + "/admin/wagons");
            return;
        }

        try {
            BigDecimal capacity = new BigDecimal(capacityStr.trim());
            Integer stationId = null;
            if (stationIdStr != null && !stationIdStr.trim().isEmpty() && !"-1".equals(stationIdStr)) {
                stationId = Integer.parseInt(stationIdStr);
            }

            if (status == null || status.trim().isEmpty()) {
                status = "Available";
            }

            Wagon wagon = new Wagon(wagonNumber, wagonType.trim(), capacity, stationId, status);
            boolean success = wagonDAO.create(wagon);

            if (success) {
                request.getSession().setAttribute("successMessage", "Wagon '" + wagonNumber + "' registered successfully.");
            } else {
                request.getSession().setAttribute("errorMessage", "Failed to register wagon.");
            }

        } catch (Exception e) {
            logger.error("Error creating wagon: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Invalid numeric value for capacity: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/wagons");
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        try {
            int wagonId = Integer.parseInt(request.getParameter("wagonId"));
            String wagonNumber = request.getParameter("wagonNumber");
            String wagonType = request.getParameter("wagonType");
            String capacityStr = request.getParameter("capacityTonnes");
            String stationIdStr = request.getParameter("currentStationId");
            String status = request.getParameter("status");

            if (wagonNumber == null || wagonNumber.trim().isEmpty() || wagonType == null || capacityStr == null) {
                request.getSession().setAttribute("errorMessage", "All wagon fields are required.");
                response.sendRedirect(request.getContextPath() + "/admin/wagons");
                return;
            }

            wagonNumber = wagonNumber.trim().toUpperCase();

            if (wagonDAO.isNumberTaken(wagonNumber, wagonId)) {
                request.getSession().setAttribute("errorMessage", "Duplicate Error: Wagon number '" + wagonNumber + "' is already assigned to another wagon.");
                response.sendRedirect(request.getContextPath() + "/admin/wagons");
                return;
            }

            Wagon wagon = wagonDAO.findById(wagonId);
            if (wagon == null) {
                request.getSession().setAttribute("errorMessage", "Wagon record not found.");
                response.sendRedirect(request.getContextPath() + "/admin/wagons");
                return;
            }

            wagon.setWagonNumber(wagonNumber);
            wagon.setWagonType(wagonType.trim());
            wagon.setCapacityTonnes(new BigDecimal(capacityStr.trim()));
            if (stationIdStr != null && !stationIdStr.trim().isEmpty() && !"-1".equals(stationIdStr)) {
                wagon.setCurrentStationId(Integer.parseInt(stationIdStr));
            } else {
                wagon.setCurrentStationId(null);
            }
            wagon.setStatus(status != null ? status.trim() : "Available");

            boolean success = wagonDAO.update(wagon);
            if (success) {
                request.getSession().setAttribute("successMessage", "Wagon '" + wagonNumber + "' updated successfully.");
            } else {
                request.getSession().setAttribute("errorMessage", "Failed to update wagon.");
            }

        } catch (Exception e) {
            logger.error("Error updating wagon: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Error updating wagon: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/wagons");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        try {
            int wagonId = Integer.parseInt(request.getParameter("id") != null ? 
                    request.getParameter("id") : request.getParameter("wagonId"));

            boolean success = wagonDAO.delete(wagonId);
            if (success) {
                request.getSession().setAttribute("successMessage", "Wagon deleted successfully.");
            } else {
                request.getSession().setAttribute("errorMessage", "Cannot delete wagon: It has linked active tracking movements or charges.");
            }
        } catch (Exception e) {
            logger.error("Error deleting wagon: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Error deleting wagon: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/wagons");
    }
}
