package com.railway.controller.admin;

import com.railway.dao.UserDAO;
import com.railway.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * Controller handling user and station operator account management,
 * role configuration, password resets, and account status toggling.
 */
@WebServlet("/admin/users")
public class UserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(UserServlet.class);

    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        this.userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<User> userList = userDAO.findAll();

        long adminCount = userList.stream().filter(User::isAdmin).count();
        long operatorCount = userList.stream().filter(u -> !u.isAdmin()).count();
        long activeCount = userList.stream().filter(User::isActive).count();

        request.setAttribute("users", userList);
        request.setAttribute("adminCount", adminCount);
        request.setAttribute("operatorCount", operatorCount);
        request.setAttribute("activeCount", activeCount);
        request.setAttribute("activeMenu", "users");

        request.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        String action = request.getParameter("action");
        if (action == null) {
            action = "add";
        }

        try {
            switch (action.toLowerCase()) {
                case "add":
                    handleAddUser(request, session);
                    break;
                case "update":
                    handleUpdateUser(request, session);
                    break;
                case "reset_password":
                    handleResetPassword(request, session);
                    break;
                case "delete":
                    handleDeleteUser(request, session, currentUser);
                    break;
                default:
                    session.setAttribute("flashError", "Unrecognized action requested.");
                    break;
            }
        } catch (Exception e) {
            logger.error("Error performing user management action '{}': {}", action, e.getMessage(), e);
            session.setAttribute("flashError", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/users");
    }

    private void handleAddUser(HttpServletRequest request, HttpSession session) {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String role = request.getParameter("role");
        String status = request.getParameter("status");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        if (userDAO.isUsernameTaken(username.trim(), 0)) {
            throw new IllegalArgumentException("Username '" + username + "' is already registered.");
        }
        if (email != null && !email.trim().isEmpty() && userDAO.isEmailTaken(email.trim(), 0)) {
            throw new IllegalArgumentException("Email address '" + email + "' is already registered to another account.");
        }

        String passwordHash = BCrypt.hashpw(password.trim(), BCrypt.gensalt());

        User newUser = new User();
        newUser.setUsername(username.trim());
        newUser.setPasswordHash(passwordHash);
        newUser.setFullName(fullName != null ? fullName.trim() : username.trim());
        newUser.setEmail(email != null ? email.trim() : "");
        newUser.setPhone(phone != null ? phone.trim() : "");
        newUser.setRole("ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "OPERATOR");
        newUser.setStatus("INACTIVE".equalsIgnoreCase(status) ? "INACTIVE" : "ACTIVE");

        boolean created = userDAO.create(newUser);
        if (created) {
            session.setAttribute("flashSuccess", "User account '" + newUser.getUsername() + "' (" + newUser.getRole() + ") registered successfully.");
        } else {
            throw new RuntimeException("Failed to insert user record into database.");
        }
    }

    private void handleUpdateUser(HttpServletRequest request, HttpSession session) {
        String idParam = request.getParameter("userId");
        if (idParam == null || idParam.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required for update.");
        }
        int userId = Integer.parseInt(idParam.trim());

        User existing = userDAO.findById(userId);
        if (existing == null) {
            throw new IllegalArgumentException("User not found.");
        }

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String role = request.getParameter("role");
        String status = request.getParameter("status");

        if (email != null && !email.trim().isEmpty() && userDAO.isEmailTaken(email.trim(), userId)) {
            throw new IllegalArgumentException("Email address '" + email + "' is already in use by another user.");
        }

        existing.setFullName(fullName != null ? fullName.trim() : existing.getFullName());
        existing.setEmail(email != null ? email.trim() : existing.getEmail());
        existing.setPhone(phone != null ? phone.trim() : existing.getPhone());
        existing.setRole("ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "OPERATOR");
        existing.setStatus("INACTIVE".equalsIgnoreCase(status) ? "INACTIVE" : "ACTIVE");

        boolean updated = userDAO.update(existing);
        if (updated) {
            session.setAttribute("flashSuccess", "User profile for '" + existing.getUsername() + "' updated successfully.");
        } else {
            throw new RuntimeException("Failed to update user record.");
        }
    }

    private void handleResetPassword(HttpServletRequest request, HttpSession session) {
        String idParam = request.getParameter("userId");
        String newPassword = request.getParameter("newPassword");

        if (idParam == null || idParam.trim().isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID and new password are required.");
        }
        int userId = Integer.parseInt(idParam.trim());

        User user = userDAO.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        String passwordHash = BCrypt.hashpw(newPassword.trim(), BCrypt.gensalt());
        boolean updated = userDAO.updatePassword(userId, passwordHash);

        if (updated) {
            session.setAttribute("flashSuccess", "Password for user '" + user.getUsername() + "' was reset successfully.");
        } else {
            throw new RuntimeException("Failed to reset password.");
        }
    }

    private void handleDeleteUser(HttpServletRequest request, HttpSession session, User currentUser) {
        String idParam = request.getParameter("userId");
        if (idParam == null || idParam.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required.");
        }
        int userId = Integer.parseInt(idParam.trim());

        if (currentUser != null && currentUser.getUserId() == userId) {
            throw new IllegalArgumentException("Security violation: You cannot delete your own active administrator account.");
        }

        User user = userDAO.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User does not exist.");
        }

        boolean deleted = userDAO.delete(userId);
        if (deleted) {
            session.setAttribute("flashSuccess", "User '" + user.getUsername() + "' deleted successfully.");
        } else {
            throw new RuntimeException("Could not delete user. The user may have associated movement records.");
        }
    }
}
