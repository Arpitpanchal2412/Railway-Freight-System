package com.railway.controller.admin;

import com.railway.dao.DemurrageRateDAO;
import com.railway.model.DemurrageRate;
import com.railway.model.User;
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
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller for Administrative Demurrage Tariff Configuration (Free Hours & Hourly Rates).
 */
@WebServlet(name = "DemurrageRateServlet", urlPatterns = {"/admin/demurrage-rates", "/admin/demurrage-rates/*"})
public class DemurrageRateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(DemurrageRateServlet.class);

    private DemurrageRateDAO demurrageRateDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.demurrageRateDAO = new DemurrageRateDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        List<DemurrageRate> rates = demurrageRateDAO.findAll();
        request.setAttribute("rates", rates);
        request.setAttribute("activeMenu", "rates");

        request.getRequestDispatcher("/WEB-INF/views/demurrage/rates.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        int adminUserId = (user != null) ? user.getUserId() : 1;

        String action = request.getParameter("action");

        if ("update".equalsIgnoreCase(action)) {
            handleUpdate(request, response, adminUserId);
        } else if ("add".equalsIgnoreCase(action)) {
            handleAdd(request, response, adminUserId);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/demurrage-rates");
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response, int adminUserId) 
            throws IOException {
        
        try {
            int rateId = Integer.parseInt(request.getParameter("rateId"));
            BigDecimal freeHours = new BigDecimal(request.getParameter("freeHours"));
            BigDecimal hourlyRate = new BigDecimal(request.getParameter("hourlyRate"));
            boolean active = "true".equalsIgnoreCase(request.getParameter("isActive")) || 
                             "on".equalsIgnoreCase(request.getParameter("isActive"));

            DemurrageRate rate = demurrageRateDAO.findById(rateId);
            if (rate == null) {
                request.getSession().setAttribute("errorMessage", "Tariff record not found.");
                response.sendRedirect(request.getContextPath() + "/admin/demurrage-rates");
                return;
            }

            rate.setFreeHours(freeHours);
            rate.setHourlyRate(hourlyRate);
            rate.setActive(active);
            rate.setEffectiveDate(Date.valueOf(LocalDate.now()));
            rate.setUpdatedBy(adminUserId);

            boolean success = demurrageRateDAO.update(rate);
            if (success) {
                request.getSession().setAttribute("successMessage", 
                        "Demurrage tariff for '" + rate.getWagonType() + "' updated successfully.");
            } else {
                request.getSession().setAttribute("errorMessage", "Failed to update demurrage tariff.");
            }

        } catch (Exception e) {
            logger.error("Error updating tariff rate: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Invalid numeric values: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/demurrage-rates");
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response, int adminUserId) 
            throws IOException {
        
        try {
            String wagonType = request.getParameter("wagonType");
            BigDecimal freeHours = new BigDecimal(request.getParameter("freeHours"));
            BigDecimal hourlyRate = new BigDecimal(request.getParameter("hourlyRate"));

            if (wagonType == null || wagonType.trim().isEmpty()) {
                request.getSession().setAttribute("errorMessage", "Wagon Type is required.");
                response.sendRedirect(request.getContextPath() + "/admin/demurrage-rates");
                return;
            }

            DemurrageRate existing = demurrageRateDAO.findByWagonType(wagonType.trim());
            if (existing != null) {
                request.getSession().setAttribute("errorMessage", "Tariff already exists for wagon type '" + wagonType + "'.");
                response.sendRedirect(request.getContextPath() + "/admin/demurrage-rates");
                return;
            }

            DemurrageRate rate = new DemurrageRate(
                    wagonType.trim(), 
                    freeHours, 
                    hourlyRate, 
                    Date.valueOf(LocalDate.now()), 
                    true, 
                    adminUserId
            );

            boolean success = demurrageRateDAO.create(rate);
            if (success) {
                request.getSession().setAttribute("successMessage", "New demurrage tariff created for '" + wagonType + "'.");
            } else {
                request.getSession().setAttribute("errorMessage", "Failed to save new tariff.");
            }

        } catch (Exception e) {
            logger.error("Error adding tariff rate: {}", e.getMessage(), e);
            request.getSession().setAttribute("errorMessage", "Error adding tariff: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/demurrage-rates");
    }
}
