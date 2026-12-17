<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Executive Dashboard - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Executive Railway Freight Dashboard</h3>
            <p class="text-muted small mb-0">System Overview &bull; Live Fleet Status &bull; Dwell &amp; Demurrage Financials</p>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/wagons" class="btn btn-outline-primary btn-sm">
                <i class="bi bi-plus-circle me-1"></i>New Wagon
            </a>
            <a href="${pageContext.request.contextPath}/reports" class="btn btn-navy btn-sm">
                <i class="bi bi-file-earmark-bar-graph me-1"></i>Generate Reports
            </a>
        </div>
    </div>

    <!-- Alert for Wagons Exceeding Permitted Free Time -->
    <c:if test="${dashboard.wagonsExceedingFreeTime > 0}">
        <div class="alert alert-danger shadow-sm border-0 d-flex align-items-center justify-content-between p-3 mb-4 rounded-3">
            <div class="d-flex align-items-center">
                <div class="p-2 bg-danger bg-opacity-25 rounded-circle me-3">
                    <i class="bi bi-exclamation-octagon-fill text-danger fs-4"></i>
                </div>
                <div>
                    <h6 class="fw-bold mb-0 text-danger">CRITICAL DWELL ALERT: ${dashboard.wagonsExceedingFreeTime} Wagon(s) Exceeded Permitted Free Hours!</h6>
                    <div class="small text-danger text-opacity-75">Demurrage charges are currently accumulating. Review dwelling list and expedite departure/invoicing.</div>
                </div>
            </div>
            <a href="#exceedingTable" class="btn btn-danger btn-sm px-3 fw-semibold">View Exceeding Wagons</a>
        </div>
    </c:if>

    <!-- Top KPI Cards Row -->
    <div class="row g-3 mb-4">
        <!-- Total Registered Wagons -->
        <div class="col-sm-6 col-xl-3">
            <div class="card stat-card bg-white h-100">
                <div class="card-body d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-bold text-uppercase" style="letter-spacing: 0.05em;">Total Wagons</div>
                        <h2 class="fw-bold text-navy mt-1 mb-0">${dashboard.totalWagons}</h2>
                        <div class="small text-muted mt-1"><i class="bi bi-boxes me-1 text-primary"></i>Active Fleet</div>
                    </div>
                    <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                        <i class="bi bi-train-freight-front-fill"></i>
                    </div>
                </div>
            </div>
        </div>

        <!-- Wagons at Stations -->
        <div class="col-sm-6 col-xl-3">
            <div class="card stat-card bg-white h-100">
                <div class="card-body d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-bold text-uppercase" style="letter-spacing: 0.05em;">At Station / Yard</div>
                        <h2 class="fw-bold text-navy mt-1 mb-0">${dashboard.wagonsAtStation}</h2>
                        <div class="small text-warning mt-1"><i class="bi bi-hourglass-split me-1"></i>Dwelling / Handling</div>
                    </div>
                    <div class="stat-icon bg-warning bg-opacity-15 text-warning">
                        <i class="bi bi-building"></i>
                    </div>
                </div>
            </div>
        </div>

        <!-- Wagons in Transit -->
        <div class="col-sm-6 col-xl-3">
            <div class="card stat-card bg-white h-100">
                <div class="card-body d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-bold text-uppercase" style="letter-spacing: 0.05em;">In Transit</div>
                        <h2 class="fw-bold text-navy mt-1 mb-0">${dashboard.wagonsInTransit}</h2>
                        <div class="small text-info mt-1"><i class="bi bi-arrow-repeat me-1"></i>En Route On Line</div>
                    </div>
                    <div class="stat-icon bg-info bg-opacity-15 text-info">
                        <i class="bi bi-signpost-2-fill"></i>
                    </div>
                </div>
            </div>
        </div>

        <!-- Demurrage Revenue -->
        <div class="col-sm-6 col-xl-3">
            <div class="card stat-card bg-white h-100">
                <div class="card-body d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-bold text-uppercase" style="letter-spacing: 0.05em;">Demurrage Revenue</div>
                        <h2 class="fw-bold text-success mt-1 mb-0">
                            ₹<fmt:formatNumber value="${dashboard.totalDemurrageRevenue}" pattern="#,##0.00" />
                        </h2>
                        <div class="small text-muted mt-1">Pending: ₹<fmt:formatNumber value="${dashboard.totalPendingAmount}" pattern="#,##0.00" /></div>
                    </div>
                    <div class="stat-icon bg-success bg-opacity-10 text-success">
                        <i class="bi bi-currency-rupee"></i>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Charts Row -->
    <div class="row g-3 mb-4">
        <!-- Monthly Revenue Trend Chart -->
        <div class="col-lg-8">
            <div class="card border-0 shadow-sm rounded-3 h-100 bg-white">
                <div class="card-header bg-white border-0 pt-3 px-4 d-flex justify-content-between align-items-center">
                    <div>
                        <h5 class="fw-bold text-navy mb-0">Demurrage Revenue Trends</h5>
                        <div class="text-muted small">Monthly demurrage invoice collections</div>
                    </div>
                    <span class="badge bg-light text-navy border">Financial Year 2026</span>
                </div>
                <div class="card-body px-4 pb-4">
                    <canvas id="revenueTrendChart" style="max-height: 280px;"></canvas>
                </div>
            </div>
        </div>

        <!-- Wagon Status Distribution Chart -->
        <div class="col-lg-4">
            <div class="card border-0 shadow-sm rounded-3 h-100 bg-white">
                <div class="card-header bg-white border-0 pt-3 px-4">
                    <h5 class="fw-bold text-navy mb-0">Fleet Operational Status</h5>
                    <div class="text-muted small">Real-time wagon allocation</div>
                </div>
                <div class="card-body px-4 pb-4 d-flex align-items-center justify-content-center">
                    <div style="width: 250px; height: 250px;">
                        <canvas id="wagonStatusChart"></canvas>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Wagons Exceeding Free Time Detail Table -->
    <c:if test="${not empty dashboard.exceedingWagonsList}">
        <div class="card border-0 shadow-sm rounded-3 mb-4 bg-white" id="exceedingTable">
            <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
                <div>
                    <h5 class="fw-bold text-danger mb-0">
                        <i class="bi bi-clock-history me-2"></i>Wagons Currently Exceeding Permitted Free Time
                    </h5>
                    <div class="text-muted small">Live calculated dwell excess at terminal freight yards</div>
                </div>
                <span class="badge bg-danger">${dashboard.wagonsExceedingFreeTime} Exceeded</span>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>WAGON NUMBER</th>
                                <th>TYPE</th>
                                <th>CURRENT STATION</th>
                                <th>ARRIVAL TIMESTAMP</th>
                                <th>DWELL TIME</th>
                                <th>FREE TIME</th>
                                <th>EXCESS HOURS</th>
                                <th>RATE / HR</th>
                                <th>EST. DEMURRAGE</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="w" items="${dashboard.exceedingWagonsList}">
                                <tr>
                                    <td class="fw-bold text-navy">
                                        <i class="bi bi-train-front me-1 text-primary"></i>${w.wagonNumber}
                                    </td>
                                    <td><span class="badge bg-light text-dark border">${w.wagonType}</span></td>
                                    <td>
                                        <div class="fw-semibold">${w.stationName}</div>
                                        <small class="text-muted">${w.stationCode}</small>
                                    </td>
                                    <td>${w.arrivalTime}</td>
                                    <td><span class="badge bg-warning text-dark">${w.dwellHours} hrs</span></td>
                                    <td>${w.freeHours} hrs</td>
                                    <td><span class="badge bg-danger">${w.excessHours} hrs</span></td>
                                    <td>₹${w.hourlyRate}</td>
                                    <td class="fw-bold text-danger">₹<fmt:formatNumber value="${w.estimatedDemurrage}" pattern="#,##0.00" /></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </c:if>

    <!-- Recent Movements & Recent Invoices Tables Row -->
    <div class="row g-3">
        <!-- Recent Wagon Movements -->
        <div class="col-lg-7">
            <div class="card border-0 shadow-sm rounded-3 bg-white h-100">
                <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
                    <div>
                        <h5 class="fw-bold text-navy mb-0">Recent Wagon Movements</h5>
                        <div class="text-muted small">Latest dispatch and arrival logs</div>
                    </div>
                    <a href="${pageContext.request.contextPath}/movements" class="btn btn-outline-primary btn-sm">View All</a>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>WAGON</th>
                                    <th>ROUTE</th>
                                    <th>TIMESTAMP</th>
                                    <th>STATUS</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="m" items="${dashboard.recentMovements}">
                                    <tr>
                                        <td class="fw-bold text-navy">
                                            <a href="${pageContext.request.contextPath}/wagons/track?wagonNumber=${m.wagonNumber}" class="text-decoration-none">
                                                ${m.wagonNumber}
                                            </a>
                                            <div class="text-muted" style="font-size: 0.72rem;">${m.wagonType}</div>
                                        </td>
                                        <td>
                                            <span class="fw-semibold">${m.sourceStationCode}</span> 
                                            <i class="bi bi-arrow-right text-muted mx-1"></i> 
                                            <span class="fw-semibold">${m.destinationStationCode}</span>
                                        </td>
                                        <td class="small text-muted">
                                            <c:choose>
                                                <c:when test="${m.departureTime != null}">
                                                    Dept: ${m.departureTime}
                                                </c:when>
                                                <c:otherwise>
                                                    Arrv: ${m.arrivalTime}
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${m.status == 'ARRIVED'}">
                                                    <span class="badge bg-warning text-dark">At Station</span>
                                                </c:when>
                                                <c:when test="${m.status == 'DEPARTED'}">
                                                    <span class="badge bg-success">Departed</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-info text-dark">In Transit</span>
                                                </c:otherwise>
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

        <!-- Recent Demurrage Invoices -->
        <div class="col-lg-5">
            <div class="card border-0 shadow-sm rounded-3 bg-white h-100">
                <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
                    <div>
                        <h5 class="fw-bold text-navy mb-0">Billing &amp; Invoices</h5>
                        <div class="text-muted small">Latest generated invoices</div>
                    </div>
                    <a href="${pageContext.request.contextPath}/invoices" class="btn btn-outline-primary btn-sm">View All</a>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>INVOICE #</th>
                                    <th>CUSTOMER</th>
                                    <th>TOTAL</th>
                                    <th>STATUS</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="inv" items="${dashboard.recentInvoices}">
                                    <tr>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/invoices/view?id=${inv.invoiceId}" class="fw-bold text-decoration-none">
                                                ${inv.invoiceNumber}
                                            </a>
                                        </td>
                                        <td class="small">${inv.customerName}</td>
                                        <td class="fw-bold">₹<fmt:formatNumber value="${inv.totalAmount}" pattern="#,##0.00" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${inv.paymentStatus == 'PAID'}">
                                                    <span class="badge bg-success">PAID</span>
                                                </c:when>
                                                <c:when test="${inv.paymentStatus == 'PENDING'}">
                                                    <span class="badge bg-warning text-dark">PENDING</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-danger">OVERDUE</span>
                                                </c:otherwise>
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
    </div>

</div>

<!-- Chart.js Render Script -->
<script>
    document.addEventListener("DOMContentLoaded", function () {
        // 1. Wagon Status Chart (Donut)
        const statusDataRaw = ${dashboard.statusChartJson != null ? dashboard.statusChartJson : '{}'};
        const statusLabels = Object.keys(statusDataRaw);
        const statusValues = Object.values(statusDataRaw);

        const statusCtx = document.getElementById('wagonStatusChart').getContext('2d');
        new Chart(statusCtx, {
            type: 'doughnut',
            data: {
                labels: statusLabels,
                datasets: [{
                    data: statusValues,
                    backgroundColor: [
                        '#10b981', // Available (green)
                        '#3b82f6', // In Transit (blue)
                        '#f59e0b', // At Station (amber)
                        '#6366f1', // Under Loading (indigo)
                        '#8b5cf6'  // Under Unloading (purple)
                    ],
                    borderWidth: 2,
                    borderColor: '#ffffff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { boxWidth: 12, font: { size: 11 } }
                    }
                },
                cutout: '68%'
            }
        });

        // 2. Demurrage Revenue Trends Chart (Bar / Line)
        const revDataRaw = ${dashboard.revenueChartJson != null ? dashboard.revenueChartJson : '{}'};
        const revLabels = Object.keys(revDataRaw).length > 0 ? Object.keys(revDataRaw) : ['Oct 2026', 'Nov 2026'];
        const revValues = Object.keys(revDataRaw).length > 0 ? Object.values(revDataRaw) : [0, ${dashboard.totalDemurrageRevenue}];

        const revCtx = document.getElementById('revenueTrendChart').getContext('2d');
        new Chart(revCtx, {
            type: 'bar',
            data: {
                labels: revLabels,
                datasets: [{
                    label: 'Revenue (₹)',
                    data: revValues,
                    backgroundColor: 'rgba(30, 58, 138, 0.85)',
                    borderColor: '#1e3a8a',
                    borderRadius: 6,
                    maxBarThickness: 45
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            callback: function(value) { return '₹' + value.toLocaleString(); }
                        },
                        grid: { color: '#f1f5f9' }
                    },
                    x: { grid: { display: false } }
                },
                plugins: {
                    legend: { display: false }
                }
            }
        });
    });
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
