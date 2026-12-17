package com.railway.controller;

import com.railway.model.User;
import com.railway.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Controller handling user authentication and session creation.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(LoginServlet.class);

    private AuthService authService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.authService = new AuthService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            redirectBasedOnRole(user, request, response);
            return;
        }

        // Pass any query status messages
        String msg = request.getParameter("msg");
        if ("logged_out".equalsIgnoreCase(msg)) {
            request.setAttribute("successMessage", "You have been logged out successfully.");
        } else if ("session_expired".equalsIgnoreCase(msg)) {
            request.setAttribute("errorMessage", "Session expired due to inactivity. Please log in again.");
        }

        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Please provide both username and password.");
            request.setAttribute("enteredUsername", username);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        User user = authService.authenticate(username, password);

        if (user != null) {
            // Mitigate session fixation by re-creating the session
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("user", user);
            newSession.setAttribute("userId", user.getUserId());
            newSession.setAttribute("username", user.getUsername());
            newSession.setAttribute("role", user.getRole());
            newSession.setAttribute("fullName", user.getFullName());
            newSession.setMaxInactiveInterval(30 * 60); // 30 minutes

            logger.info("Created active session {} for {} ({})", 
                    newSession.getId(), user.getUsername(), user.getRole());

            redirectBasedOnRole(user, request, response);
        } else {
            request.setAttribute("errorMessage", "Invalid credentials or account is inactive.");
            request.setAttribute("enteredUsername", username);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }

    private void redirectBasedOnRole(User user, HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        String contextPath = request.getContextPath();
        if (user.isAdmin()) {
            response.sendRedirect(contextPath + "/admin/dashboard");
        } else {
            response.sendRedirect(contextPath + "/operator/dashboard");
        }
    }
}
