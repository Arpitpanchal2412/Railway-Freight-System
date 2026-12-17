<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Station Operations Dashboard - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Terminal Freight Operator Dashboard</h3>
            <p class="text-muted small mb-0">Yard Operations &bull; Arrival / Departure Logging &bull; Dwell Monitoring</p>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/operator/arrivals" class="btn btn-primary btn-sm">
                <i class="bi bi-arrow-down-left-square me-1"></i>Register Arrival
            </a>
            <a href="${pageContext.request.contextPath}/operator/departures" class="btn btn-outline-primary btn-sm">
                <i class="bi bi-arrow-up-right-square me-1"></i>Register Departure
            </a>
            <a href="${pageContext.request.contextPath}/operator/demurrage" class="btn btn-navy btn-sm">
                <i class="bi bi-calculator me-1"></i>Calculate Demurrage
            </a>
        </div>
    </div>

    <!-- Free Time Exceeded Alert -->
    <c:if test="${wagonsExceedingFreeTime > 0}">
        <div class="alert alert-danger shadow-sm border-0 d-flex align-items-center justify-content-between p-3 mb-4 rounded-3">
            <div class="d-flex align-items-center">
                <div class="p-2 bg-danger bg-opacity-25 rounded-circle me-3">
                    <i class="bi bi-hourglass-bottom text-danger fs-4"></i>
                </div>
                <div>
                    <h6 class="fw-bold mb-0 text-danger">ATTENTION: ${wagonsExceedingFreeTime} Wagon(s) Exceeded Permitted Dwell Free Time!</h6>
                    <div class="small text-danger text-opacity-75">These wagons require immediate release or demurrage calculation upon departure.</div>
                </div>
            </div>
            <a href="${pageContext.request.contextPath}/operator/demurrage" class="btn btn-danger btn-sm px-3 fw-semibold">Process Demurrage</a>
        </div>
    </c:if>

    <!-- Operational KPI Cards -->
    <div class="row g-3 mb-4">
        <div class="col-sm-6 col-xl-3">
            <div class="card stat-card bg-white h-100">
                <div class="card-body d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-bold text-uppercase">Total Fleet Wagons</div>
                        <h2 class="fw-bold text-navy mt-1 mb-0">${totalWagons}</h2>
                        <div class="small text-muted mt-1"><i class="bi bi-train-front text-primary me-1"></i>Active Rolling Stock</div>
                    </div>
                    <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                        <i class="bi bi-boxes"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-sm-6 col-xl-3">
            <div class="card stat-card bg-white h-100">
                <div class="card-body d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-bold text-uppercase">Wagons at Yards</div>
                        <h2 class="fw-bold text-warning mt-1 mb-0">${wagonsAtStation}</h2>
                        <div class="small text-muted mt-1"><i class="bi bi-geo-alt text-warning me-1"></i>Station Handling</div>
                    </div>
                    <div class="stat-icon bg-warning bg-opacity-15 text-warning">
                        <i class="bi bi-building"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-sm-6 col-xl-3">
            <div class="card stat-card bg-white h-100">
                <div class="card-body d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-bold text-uppercase">Wagons in Transit</div>
                        <h2 class="fw-bold text-info mt-1 mb-0">${wagonsInTransit}</h2>
                        <div class="small text-muted mt-1"><i class="bi bi-arrow-left-right text-info me-1"></i>Moving On Network</div>
                    </div>
                    <div class="stat-icon bg-info bg-opacity-15 text-info">
                        <i class="bi bi-signpost-2"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-sm-6 col-xl-3">
            <div class="card stat-card bg-white h-100">
                <div class="card-body d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-bold text-uppercase">Overdue Dwell Wagons</div>
                        <h2 class="fw-bold text-danger mt-1 mb-0">${wagonsExceedingFreeTime}</h2>
                        <div class="small text-danger mt-1"><i class="bi bi-clock-history me-1"></i>Demurrage Due</div>
                    </div>
                    <div class="stat-icon bg-danger bg-opacity-10 text-danger">
                        <i class="bi bi-exclamation-triangle"></i>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Active Dwelling Wagons Table -->
    <div class="card border-0 shadow-sm rounded-3 mb-4 bg-white">
        <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
            <div>
                <h5 class="fw-bold text-navy mb-0">Active Station Wagons (Awaiting Departure)</h5>
                <div class="text-muted small">Wagons currently staged at terminal sidings</div>
            </div>
            <a href="${pageContext.request.contextPath}/operator/departures" class="btn btn-outline-primary btn-sm">
                <i class="bi bi-box-arrow-up-right me-1"></i>Record Departure
            </a>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>WAGON #</th>
                            <th>TYPE</th>
                            <th>ORIGIN</th>
                            <th>DESTINATION</th>
                            <th>ARRIVAL TIME</th>
                            <th>OPERATOR</th>
                            <th>ACTION</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty dwellingMovements}">
                                <c:forEach var="m" items="${dwellingMovements}">
                                    <tr>
                                        <td class="fw-bold text-navy">
                                            <i class="bi bi-train-front me-1 text-primary"></i>${m.wagonNumber}
                                        </td>
                                        <td><span class="badge bg-light text-dark border">${m.wagonType}</span></td>
                                        <td>${m.sourceStationCode} - ${m.sourceStationName}</td>
                                        <td><strong class="text-primary">${m.destinationStationCode}</strong></td>
                                        <td class="small text-muted">${m.arrivalTime}</td>
                                        <td>${m.operatorName != null ? m.operatorName : 'Terminal Yard'}</td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/operator/departures?movementId=${m.movementId}" class="btn btn-sm btn-outline-success">
                                                <i class="bi bi-check2-circle me-1"></i>Depart &amp; Bill
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="7" class="text-center py-4 text-muted">
                                        No wagons currently dwelling at this terminal.
                                    </td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Recent Activity Row -->
    <div class="row g-3">
        <!-- Recent Movements -->
        <div class="col-lg-7">
            <div class="card border-0 shadow-sm rounded-3 bg-white h-100">
                <div class="card-header bg-white border-bottom py-3 px-4">
                    <h5 class="fw-bold text-navy mb-0">Recent Movement Activity</h5>
                    <div class="text-muted small">Latest wagon tracking dispatches</div>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>WAGON</th>
                                    <th>ROUTE</th>
                                    <th>STATUS</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="m" items="${recentMovements}">
                                    <tr>
                                        <td class="fw-bold text-navy">${m.wagonNumber}</td>
                                        <td>${m.sourceStationCode} &rarr; ${m.destinationStationCode}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${m.status == 'ARRIVED'}"><span class="badge bg-warning text-dark">At Station</span></c:when>
                                                <c:when test="${m.status == 'DEPARTED'}"><span class="badge bg-success">Departed</span></c:when>
                                                <c:otherwise><span class="badge bg-info text-dark">In Transit</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

        <!-- Pending Invoices Quick View -->
        <div class="col-lg-5">
            <div class="card border-0 shadow-sm rounded-3 bg-white h-100">
                <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
                    <div>
                        <h5 class="fw-bold text-navy mb-0">Pending Invoices</h5>
                        <div class="text-muted small">Awaiting payment settlement</div>
                    </div>
                    <a href="${pageContext.request.contextPath}/invoices" class="btn btn-outline-primary btn-sm">All Invoices</a>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>INVOICE #</th>
                                    <th>CUSTOMER</th>
                                    <th>AMOUNT</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="inv" items="${pendingInvoices}">
                                    <tr>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/invoices/view?id=${inv.invoiceId}" class="fw-bold text-decoration-none">
                                                ${inv.invoiceNumber}
                                            </a>
                                        </td>
                                        <td class="small">${inv.customerName}</td>
                                        <td class="fw-bold text-danger">₹<fmt:formatNumber value="${inv.totalAmount}" pattern="#,##0.00" /></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>

</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
