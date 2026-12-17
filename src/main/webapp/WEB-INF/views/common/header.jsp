<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle != null ? pageTitle : 'Railway Freight Wagon Tracking & Demurrage System'}</title>
    
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <!-- Chart.js for Interactive Charts -->
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <!-- Custom Theme CSS -->
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>

    <!-- Include Sidebar Navigation -->
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

    <!-- Top Navigation Bar -->
    <header class="top-navbar">
        <div class="d-flex align-items-center gap-3">
            <span class="fs-5 fw-bold text-navy">
                <i class="bi bi-train-front text-primary me-2"></i>Freight Control Center
            </span>
            <span class="badge bg-light text-secondary border d-none d-md-inline-block">
                <i class="bi bi-broadcast text-success me-1"></i> Live Network
            </span>
        </div>

        <div class="d-flex align-items-center gap-3">
            <!-- User Status & Role Badge -->
            <div class="text-end d-none d-sm-block">
                <div class="fw-semibold small text-dark">${sessionScope.fullName != null ? sessionScope.fullName : sessionScope.username}</div>
                <div class="badge ${sessionScope.role == 'ADMIN' ? 'bg-danger' : 'bg-primary'} text-uppercase" style="font-size: 0.68rem; letter-spacing: 0.05em;">
                    ${sessionScope.role}
                </div>
            </div>

            <div class="dropdown">
                <button class="btn btn-light rounded-circle p-2 shadow-sm" type="button" data-bs-toggle="dropdown" aria-expanded="false">
                    <i class="bi bi-person-circle fs-5 text-navy"></i>
                </button>
                <ul class="dropdown-menu dropdown-menu-end shadow border-0 mt-2">
                    <li class="px-3 py-2 border-bottom">
                        <div class="small fw-bold text-navy">${sessionScope.fullName}</div>
                        <div class="text-muted" style="font-size: 0.75rem;">@${sessionScope.username}</div>
                    </li>
                    <c:if test="${sessionScope.role == 'ADMIN'}">
                        <li>
                            <a class="dropdown-item py-2" href="${pageContext.request.contextPath}/admin/users">
                                <i class="bi bi-people me-2 text-primary"></i>User Management
                            </a>
                        </li>
                    </c:if>
                    <li>
                        <a class="dropdown-item py-2 text-danger" href="${pageContext.request.contextPath}/logout">
                            <i class="bi bi-box-arrow-right me-2"></i>Sign Out
                        </a>
                    </li>
                </ul>
            </div>
        </div>
    </header>

    <!-- Main Content Area Starts -->
    <main class="main-content">
