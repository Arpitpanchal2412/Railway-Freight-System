<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<aside class="app-sidebar">
    <!-- Brand / Logo -->
    <div class="sidebar-brand">
        <i class="bi bi-train-freight-front-fill text-info fs-3"></i>
        <div>
            <div class="fw-bold leading-tight">RAIL FREIGHT</div>
            <div class="text-white-50" style="font-size: 0.72rem; letter-spacing: 0.05em;">TRACK &amp; DEMURRAGE</div>
        </div>
    </div>

    <!-- Navigation Menu -->
    <ul class="sidebar-menu">

        <c:choose>
            <%-- ADMIN MENU ITEMS --%>
            <c:when test="${sessionScope.role == 'ADMIN'}">
                <li class="nav-heading text-uppercase px-3 pt-3 pb-1 text-white-50 small fw-bold" style="font-size: 0.7rem; letter-spacing: 0.08em;">
                    EXECUTIVE CONTROLS
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/dashboard" class="${activeMenu == 'admin-dashboard' ? 'active' : ''}">
                        <i class="bi bi-speedometer2"></i>
                        <span>Executive Dashboard</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/wagons" class="${activeMenu == 'wagons' ? 'active' : ''}">
                        <i class="bi bi-box-seam"></i>
                        <span>Wagon Management</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/stations" class="${activeMenu == 'stations' ? 'active' : ''}">
                        <i class="bi bi-geo-alt"></i>
                        <span>Station Management</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/demurrage-rates" class="${activeMenu == 'rates' ? 'active' : ''}">
                        <i class="bi bi-sliders"></i>
                        <span>Demurrage Tariff Rates</span>
                    </a>
                </li>

                <li class="nav-heading text-uppercase px-3 pt-3 pb-1 text-white-50 small fw-bold" style="font-size: 0.7rem; letter-spacing: 0.08em;">
                    TRACKING &amp; BILLING
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/wagons/track" class="${activeMenu == 'tracking' ? 'active' : ''}">
                        <i class="bi bi-pin-map"></i>
                        <span>Wagon Tracking</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/movements" class="${activeMenu == 'movements' ? 'active' : ''}">
                        <i class="bi bi-clock-history"></i>
                        <span>Movement History</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/invoices" class="${activeMenu == 'invoices' ? 'active' : ''}">
                        <i class="bi bi-receipt"></i>
                        <span>Demurrage Invoices</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/payments" class="${activeMenu == 'payments' ? 'active' : ''}">
                        <i class="bi bi-cash-stack"></i>
                        <span>Payment Records</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/reports" class="${activeMenu == 'reports' ? 'active' : ''}">
                        <i class="bi bi-bar-chart-line"></i>
                        <span>Reports &amp; Analytics</span>
                    </a>
                </li>

                <li class="nav-heading text-uppercase px-3 pt-3 pb-1 text-white-50 small fw-bold" style="font-size: 0.7rem; letter-spacing: 0.08em;">
                    ADMINISTRATION
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/users" class="${activeMenu == 'users' ? 'active' : ''}">
                        <i class="bi bi-people"></i>
                        <span>User Management</span>
                    </a>
                </li>
            </c:when>

            <%-- OPERATOR MENU ITEMS --%>
            <c:otherwise>
                <li class="nav-heading text-uppercase px-3 pt-3 pb-1 text-white-50 small fw-bold" style="font-size: 0.7rem; letter-spacing: 0.08em;">
                    YARD OPERATIONS
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/operator/dashboard" class="${activeMenu == 'operator-dashboard' ? 'active' : ''}">
                        <i class="bi bi-speedometer"></i>
                        <span>Operator Dashboard</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/operator/arrivals" class="${activeMenu == 'arrivals' ? 'active' : ''}">
                        <i class="bi bi-arrow-down-left-square"></i>
                        <span>Register Arrival</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/operator/departures" class="${activeMenu == 'departures' ? 'active' : ''}">
                        <i class="bi bi-arrow-up-right-square"></i>
                        <span>Register Departure</span>
                    </a>
                </li>

                <li class="nav-heading text-uppercase px-3 pt-3 pb-1 text-white-50 small fw-bold" style="font-size: 0.7rem; letter-spacing: 0.08em;">
                    TRACKING &amp; CHARGES
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/wagons/track" class="${activeMenu == 'tracking' ? 'active' : ''}">
                        <i class="bi bi-pin-map"></i>
                        <span>Track Wagon Status</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/operator/demurrage" class="${activeMenu == 'demurrage' ? 'active' : ''}">
                        <i class="bi bi-calculator"></i>
                        <span>Demurrage Calculator</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/invoices" class="${activeMenu == 'invoices' ? 'active' : ''}">
                        <i class="bi bi-receipt"></i>
                        <span>Invoices</span>
                    </a>
                </li>
                <li>
                    <a href="${pageContext.request.contextPath}/payments" class="${activeMenu == 'payments' ? 'active' : ''}">
                        <i class="bi bi-cash-stack"></i>
                        <span>Payments</span>
                    </a>
                </li>
            </c:otherwise>
        </c:choose>

    </ul>

    <!-- Logout Item at Bottom -->
    <div class="p-3 border-top border-secondary border-opacity-25">
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light w-100 btn-sm text-start d-flex align-items-center gap-2">
            <i class="bi bi-box-arrow-left text-danger"></i>
            <span>Sign Out</span>
        </a>
    </div>
</aside>
