package com.railway.filter;

import com.railway.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Enterprise Authentication & Authorization Security Filter.
 * Enforces role-based access control, protects administrative paths,
 * and sets essential HTTP security headers.
 */
@WebFilter(filterName = "AuthenticationFilter", urlPatterns = {"/*"})
public class AuthenticationFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);

    @Override
    public void init(FilterConfig filterConfig) {
        logger.info("Authentication & Security Filter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Security headers to prevent caching sensitive data and clickjacking
        httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        httpResponse.setHeader("Pragma", "no-cache");
        httpResponse.setDateHeader("Expires", 0);
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        httpResponse.setHeader("X-Frame-Options", "SAMEORIGIN");

        String contextPath = httpRequest.getContextPath();
        String uri = httpRequest.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Whitelist public endpoints and static assets
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        // 1. Authentication Check: Ensure user is logged in
        if (currentUser == null) {
            logger.warn("Unauthenticated access attempt to protected path: {}", path);
            httpResponse.sendRedirect(contextPath + "/login?msg=session_expired");
            return;
        }

        // 2. Authorization Check: Restrict /admin/* endpoints exclusively to ADMIN role
        if (path.startsWith("/admin/") && !currentUser.isAdmin()) {
            logger.warn("Forbidden access attempt by operator '{}' to administrative route: {}", 
                    currentUser.getUsername(), path);
            httpResponse.sendRedirect(contextPath + "/operator/dashboard?error=access_denied");
            return;
        }

        // Authorized: continue filter chain
        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/") ||
               path.equals("") ||
               path.equals("/index.jsp") ||
               path.equals("/login") ||
               path.equals("/logout") ||
               path.startsWith("/assets/") ||
               path.equals("/favicon.ico");
    }

    @Override
    public void destroy() {
        logger.info("Authentication & Security Filter destroyed.");
    }
}
