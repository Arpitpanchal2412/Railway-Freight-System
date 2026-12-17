<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Reports & Analytics - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header & Action Bar -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 d-print-none">
        <div>
            <h3 class="fw-bold text-navy mb-1">Reports &amp; Freight Analytics</h3>
            <p class="text-muted small mb-0">Operational intelligence, station yard distributions, and financial demurrage recoveries</p>
        </div>
        <div class="d-flex gap-2">
            <button onclick="window.print()" class="btn btn-outline-secondary">
                <i class="bi bi-printer me-1"></i>Print Report
            </button>
        </div>
    </div>

    <!-- Navigation Tabs -->
    <ul class="nav nav-pills mb-4 bg-white p-2 rounded-3 shadow-sm d-print-none">
        <li class="nav-item">
            <a class="nav-link ${activeTab == 'movements' ? 'active bg-navy text-white' : 'text-secondary'}" 
               href="${pageContext.request.contextPath}/reports?tab=movements">
                <i class="bi bi-clock-history me-1"></i>Wagon Movements
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activeTab == 'station_wagons' ? 'active bg-navy text-white' : 'text-secondary'}" 
               href="${pageContext.request.contextPath}/reports?tab=station_wagons">
                <i class="bi bi-buildings me-1"></i>Station-wise Wagons
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activeTab == 'demurrage' ? 'active bg-navy text-white' : 'text-secondary'}" 
               href="${pageContext.request.contextPath}/reports?tab=demurrage">
                <i class="bi bi-calculator me-1"></i>Demurrage Collections
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activeTab == 'pending_invoices' ? 'active bg-navy text-white' : 'text-secondary'}" 
               href="${pageContext.request.contextPath}/reports?tab=pending_invoices">
                <i class="bi bi-receipt-cutoff me-1"></i>Pending Invoices
            </a>
        </li>
    </ul>

    <!-- ========================================== -->
    <!-- TAB 1: WAGON MOVEMENTS REPORT             -->
    <!-- ========================================== -->
    <c:if test="${activeTab == 'movements'}">
        <div class="card border-0 shadow-sm rounded-3 bg-white mb-4">
            <!-- Filter Bar -->
            <div class="card-header bg-white border-bottom py-3 px-4 d-print-none">
                <form action="${pageContext.request.contextPath}/reports" method="GET" class="row g-2 align-items-center">
                    <input type="hidden" name="tab" value="movements">

                    <div class="col-12 col-md-4">
                        <select name="status" class="form-select form-select-sm">
                            <option value="ALL">All Movement Statuses</option>
                            <option value="IN_TRANSIT" ${selectedStatus == 'IN_TRANSIT' ? 'selected' : ''}>In Transit</option>
                            <option value="ARRIVED" ${selectedStatus == 'ARRIVED' ? 'selected' : ''}>Arrived (At Station)</option>
                            <option value="DEPARTED" ${selectedStatus == 'DEPARTED' ? 'selected' : ''}>Departed</option>
                        </select>
                    </div>

                    <div class="col-12 col-md-5">
                        <select name="stationId" class="form-select form-select-sm">
                            <option value="">All Stations / Terminals</option>
                            <c:forEach var="stn" items="${stations}">
                                <option value="${stn.stationId}" ${selectedStation == stn.stationId ? 'selected' : ''}>
                                    ${stn.stationCode} - ${stn.stationName}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-12 col-md-3 d-flex gap-2">
                        <button type="submit" class="btn btn-navy btn-sm w-100">
                            <i class="bi bi-funnel me-1"></i>Apply Filter
                        </button>
                        <a href="${pageContext.request.contextPath}/reports?tab=movements" class="btn btn-outline-secondary btn-sm">Reset</a>
                    </div>
                </form>
            </div>

            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>LOG #</th>
                                <th>WAGON #</th>
                                <th>TYPE</th>
                                <th>ORIGIN</th>
                                <th>DESTINATION</th>
                                <th>ARRIVAL TIMESTAMP</th>
                                <th>DEPARTURE TIMESTAMP</th>
                                <th>STATUS</th>
                                <th>OPERATOR</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty movementList}">
                                    <c:forEach var="mov" items="${movementList}">
                                        <tr>
                                            <td class="fw-semibold text-secondary">#${mov.movementId}</td>
                                            <td class="fw-bold font-monospace text-navy">${mov.wagonNumber}</td>
                                            <td class="small text-muted">${mov.wagonType}</td>
                                            <td><span class="badge bg-light text-dark border">${mov.sourceStationCode}</span></td>
                                            <td><span class="badge bg-light text-primary border">${mov.destinationStationCode}</span></td>
                                            <td class="small">
                                                <c:choose>
                                                    <c:when test="${not empty mov.arrivalTime}">
                                                        <fmt:formatDate value="${mov.arrivalTime}" pattern="dd-MMM-yyyy HH:mm"/>
                                                    </c:when>
                                                    <c:otherwise><span class="text-muted italic">-</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="small">
                                                <c:choose>
                                                    <c:when test="${not empty mov.departureTime}">
                                                        <fmt:formatDate value="${mov.departureTime}" pattern="dd-MMM-yyyy HH:mm"/>
                                                    </c:when>
                                                    <c:otherwise><span class="badge bg-warning-subtle text-warning-emphasis">At Station</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${mov.status == 'ARRIVED'}">
                                                        <span class="badge bg-primary-subtle text-primary border border-primary">ARRIVED</span>
                                                    </c:when>
                                                    <c:when test="${mov.status == 'IN_TRANSIT'}">
                                                        <span class="badge bg-info-subtle text-info-emphasis border border-info">IN TRANSIT</span>
                                                    </c:when>
                                                    <c:when test="${mov.status == 'DEPARTED'}">
                                                        <span class="badge bg-success-subtle text-success border border-success">DEPARTED</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-secondary">${mov.status}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="small text-muted">${mov.operatorName != null ? mov.operatorName : 'Automated System'}</td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="9" class="text-center py-5 text-muted">
                                            No wagon movement records match the selected filter.
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </c:if>

    <!-- ========================================== -->
    <!-- TAB 2: STATION-WISE WAGONS REPORT          -->
    <!-- ========================================== -->
    <c:if test="${activeTab == 'station_wagons'}">
        <div class="row g-4 mb-4">
            <div class="col-12 col-lg-7">
                <div class="card border-0 shadow-sm rounded-3 bg-white p-4">
                    <h5 class="fw-bold text-navy mb-3">Terminal Yard Capacity &amp; Distribution</h5>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>STATION CODE</th>
                                    <th>STATION NAME</th>
                                    <th class="text-center">AT STATION</th>
                                    <th class="text-center">LOADING</th>
                                    <th class="text-center">UNLOADING</th>
                                    <th class="text-center fw-bold text-navy">TOTAL</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="stat" items="${stationStats}">
                                    <tr>
                                        <td class="fw-bold text-navy">${stat.station.stationCode}</td>
                                        <td>${stat.station.stationName}</td>
                                        <td class="text-center"><span class="badge bg-info-subtle text-info border">${stat.atStation}</span></td>
                                        <td class="text-center"><span class="badge bg-warning-subtle text-warning-emphasis border">${stat.underLoading}</span></td>
                                        <td class="text-center"><span class="badge bg-danger-subtle text-danger border">${stat.underUnloading}</span></td>
                                        <td class="text-center fw-bold fs-6 text-navy">${stat.totalWagons}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <div class="col-12 col-lg-5">
                <div class="card border-0 shadow-sm rounded-3 bg-white p-4">
                    <h5 class="fw-bold text-navy mb-3">Station Wagon Distribution</h5>
                    <canvas id="stationWagonsChart" style="max-height: 280px;"></canvas>
                    <div class="mt-3 text-center small text-muted">
                        <i class="bi bi-truck me-1"></i> Wagons Currently In Transit: <strong>${inTransitCount}</strong>
                    </div>
                </div>
            </div>
        </div>

        <script>
        document.addEventListener("DOMContentLoaded", function() {
            const ctx = document.getElementById('stationWagonsChart');
            if (ctx) {
                new Chart(ctx, {
                    type: 'bar',
                    data: {
                        labels: [
                            <c:forEach var="lbl" items="${chartLabels}" varStatus="status">
                                '${lbl}'<c:if test="${!status.last}">,</c:if>
                            </c:forEach>
                        ],
                        datasets: [{
                            label: 'Station Wagon Inventory',
                            data: [
                                <c:forEach var="cnt" items="${chartCounts}" varStatus="status">
                                    ${cnt}<c:if test="${!status.last}">,</c:if>
                                </c:forEach>
                            ],
                            backgroundColor: '#1e3a8a',
                            borderRadius: 6
                        }]
                    },
                    options: {
                        responsive: true,
                        plugins: { legend: { display: false } },
                        scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
                    }
                });
            }
        });
        </script>
    </c:if>

    <!-- ========================================== -->
    <!-- TAB 3: DEMURRAGE COLLECTIONS REPORT        -->
    <!-- ========================================== -->
    <c:if test="${activeTab == 'demurrage'}">
        <div class="row g-3 mb-4">
            <div class="col-12 col-sm-6 col-xl-4">
                <div class="card stat-card p-3">
                    <div class="d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-semibold text-uppercase">Total Assessed Demurrage</div>
                            <h3 class="fw-bold text-navy mt-1 mb-0">₹<fmt:formatNumber value="${totalDemurrage}" type="number" minFractionDigits="2" maxFractionDigits="2"/></h3>
                        </div>
                        <div class="rounded-circle p-3 bg-light text-primary">
                            <i class="bi bi-cash-stack fs-3"></i>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-12 col-sm-6 col-xl-4">
                <div class="card stat-card p-3">
                    <div class="d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-semibold text-uppercase">Chargeable Overstay Hours</div>
                            <h3 class="fw-bold text-danger mt-1 mb-0">${totalChargeableHours} hrs</h3>
                        </div>
                        <div class="rounded-circle p-3 bg-light text-danger">
                            <i class="bi bi-hourglass-bottom fs-3"></i>
                        </div>
                    </div>
                </div>
            </div>

            <div class="col-12 col-sm-6 col-xl-4">
                <div class="card stat-card p-3">
                    <div class="d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-semibold text-uppercase">Demurrage Incidents</div>
                            <h3 class="fw-bold text-dark mt-1 mb-0">${totalChargesCount}</h3>
                        </div>
                        <div class="rounded-circle p-3 bg-light text-secondary">
                            <i class="bi bi-exclamation-octagon fs-3"></i>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="card border-0 shadow-sm rounded-3 bg-white">
            <div class="card-header bg-white border-bottom py-3 px-4">
                <h5 class="fw-bold text-navy mb-0">Assessed Demurrage Ledger</h5>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>CHARGE #</th>
                                <th>WAGON #</th>
                                <th>STATION</th>
                                <th>ARRIVAL</th>
                                <th>DEPARTURE</th>
                                <th class="text-center">ACTUAL DWELL</th>
                                <th class="text-center">FREE TIME</th>
                                <th class="text-center">EXCESS</th>
                                <th class="text-end">TARIFF RATE</th>
                                <th class="text-end fw-bold">TOTAL CHARGE</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="chg" items="${demurrageCharges}">
                                <tr>
                                    <td>#${chg.chargeId}</td>
                                    <td class="font-monospace fw-bold text-navy">${chg.wagonNumber}</td>
                                    <td><span class="badge bg-light text-dark border">${chg.stationCode}</span></td>
                                    <td class="small"><fmt:formatDate value="${chg.arrivalTime}" pattern="dd-MMM-yyyy HH:mm"/></td>
                                    <td class="small"><fmt:formatDate value="${chg.departureTime}" pattern="dd-MMM-yyyy HH:mm"/></td>
                                    <td class="text-center">${chg.actualHours} hrs</td>
                                    <td class="text-center text-success">${chg.permittedFreeHours} hrs</td>
                                    <td class="text-center fw-bold text-danger">${chg.chargeableHours} hrs</td>
                                    <td class="text-end">₹<fmt:formatNumber value="${chg.hourlyRate}" type="number" minFractionDigits="2" maxFractionDigits="2"/>/hr</td>
                                    <td class="text-end fw-bold text-navy">₹<fmt:formatNumber value="${chg.demurrageAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </c:if>

    <!-- ========================================== -->
    <!-- TAB 4: PENDING INVOICES REPORT             -->
    <!-- ========================================== -->
    <c:if test="${activeTab == 'pending_invoices'}">
        <div class="card border-0 shadow-sm rounded-3 bg-white">
            <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
                <div>
                    <h5 class="fw-bold text-navy mb-0">Pending Invoice Aging &amp; Recovery</h5>
                    <div class="text-muted small">Outstanding invoices awaiting remittance from freight consignees</div>
                </div>
                <div>
                    <span class="badge bg-warning-subtle text-warning-emphasis fs-6 px-3 py-2 border border-warning">
                        Total Pending: ₹<fmt:formatNumber value="${totalPending}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                    </span>
                </div>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>INVOICE #</th>
                                <th>INVOICE DATE</th>
                                <th>CUSTOMER / CONSIGNEE</th>
                                <th>GSTIN</th>
                                <th>WAGON &amp; YARD</th>
                                <th>DEMURRAGE</th>
                                <th>GST TAX</th>
                                <th class="fw-bold">TOTAL OUTSTANDING</th>
                                <th class="text-end pe-4">ACTION</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty pendingInvoices}">
                                    <c:forEach var="inv" items="${pendingInvoices}">
                                        <tr>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/invoices?action=view&id=${inv.invoiceId}" class="fw-bold text-navy text-decoration-none">
                                                    ${inv.invoiceNumber}
                                                </a>
                                            </td>
                                            <td class="small"><fmt:formatDate value="${inv.invoiceDate}" pattern="dd-MMM-yyyy HH:mm"/></td>
                                            <td class="fw-semibold">${inv.customerName}</td>
                                            <td class="small text-muted font-monospace">${not empty inv.customerGst ? inv.customerGst : '-'}</td>
                                            <td>
                                                <span class="badge bg-light text-dark border font-monospace">${inv.wagonNumber}</span>
                                                <span class="badge bg-light text-secondary">${inv.stationCode}</span>
                                            </td>
                                            <td>₹<fmt:formatNumber value="${inv.demurrageAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                            <td class="text-muted">₹<fmt:formatNumber value="${inv.taxAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                            <td class="fw-bold text-danger">₹<fmt:formatNumber value="${inv.totalAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                            <td class="text-end pe-4">
                                                <a href="${pageContext.request.contextPath}/invoices?action=view&id=${inv.invoiceId}" class="btn btn-sm btn-outline-primary">
                                                    <i class="bi bi-eye me-1"></i>View &amp; Collect
                                                </a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="9" class="text-center py-5 text-muted">
                                            <i class="bi bi-check-circle-fill text-success display-4 d-block mb-3"></i>
                                            <h6>All Invoices Settled!</h6>
                                            <p class="small text-muted mb-0">No outstanding or pending demurrage invoices at this time.</p>
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </c:if>

</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
