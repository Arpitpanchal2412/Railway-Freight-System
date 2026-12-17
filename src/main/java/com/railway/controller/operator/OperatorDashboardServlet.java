package com.railway.controller.operator;

import com.railway.model.User;
import com.railway.service.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

/**
 * Controller serving the Field Station Operator Dashboard.
 */
@WebServlet(name = "OperatorDashboardServlet", urlPatterns = {"/operator/dashboard"})
public class OperatorDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(OperatorDashboardServlet.class);

    private DashboardService dashboardService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.dashboardService = new DashboardService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        int userId = (user != null) ? user.getUserId() : 0;

        try {
            Map<String, Object> data = dashboardService.getOperatorDashboardData(userId);
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                request.setAttribute(entry.getKey(), entry.getValue());
            }
            request.setAttribute("activeMenu", "operator-dashboard");
            request.getRequestDispatcher("/WEB-INF/views/operator/dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Error loading operator dashboard: {}", e.getMessage(), e);
            request.setAttribute("errorMessage", "Error loading operator dashboard: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/operator/dashboard.jsp").forward(request, response);
        }
    }
}
