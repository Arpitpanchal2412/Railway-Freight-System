<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Demurrage Calculator &amp; Charges - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Automated Demurrage Calculation &amp; Charge Ledger</h3>
            <p class="text-muted small mb-0">Compute dwell-time excess hours, apply statutory railway tariffs, and generate billing charges</p>
        </div>
        <div>
            <a href="${pageContext.request.contextPath}/invoices" class="btn btn-navy btn-sm">
                <i class="bi bi-receipt me-1"></i>Go to Demurrage Invoices
            </a>
        </div>
    </div>

    <!-- On-Demand Demurrage Calculator Simulator Card -->
    <div class="card border-0 shadow-sm rounded-3 mb-4 bg-white">
        <div class="card-header bg-navy text-white py-3 px-4">
            <h5 class="fw-bold mb-0"><i class="bi bi-calculator me-2 text-warning"></i>Demurrage Calculation Simulator</h5>
            <div class="text-white-50 small">Compute estimated dwell charges for any operational departure scenario</div>
        </div>
        <div class="card-body p-4">
            <c:if test="${not empty calcError}">
                <div class="alert alert-danger py-2 small mb-3">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>${calcError}
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/operator/demurrage" method="post" class="row g-3">
                <div class="col-md-4">
                    <label class="form-label small fw-bold text-muted">WAGON TYPE CLASSIFICATION</label>
                    <select name="wagonType" class="form-select" required>
                        <c:forEach var="r" items="${rates}">
                            <option value="${r.wagonType}" ${selectedWagonType == r.wagonType ? 'selected' : ''}>
                                ${r.wagonType} (Free: ${r.freeHours}h, ₹${r.hourlyRate}/h)
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label small fw-bold text-muted">ARRIVAL DATE &amp; TIME</label>
                    <input type="datetime-local" name="arrivalTime" class="form-control" 
                           value="${selectedArrival != null ? selectedArrival : defaultArrival}" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label small fw-bold text-muted">DEPARTURE DATE &amp; TIME</label>
                    <input type="datetime-local" name="departureTime" class="form-control" 
                           value="${selectedDeparture != null ? selectedDeparture : defaultDeparture}" required>
                </div>
                <div class="col-12 text-end">
                    <button type="submit" class="btn btn-navy px-4">
                        <i class="bi bi-gear-wide-connected me-1"></i>Calculate Dwell Breakdown
                    </button>
                </div>
            </form>

            <!-- Detailed Breakdown Result Card -->
            <c:if test="${not empty breakdown}">
                <div class="mt-4 p-4 rounded-3 ${breakdown.isExceeded ? 'bg-danger bg-opacity-10 border border-danger' : 'bg-success bg-opacity-10 border border-success'}">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h6 class="fw-bold ${breakdown.isExceeded ? 'text-danger' : 'text-success'} mb-0">
                            <i class="bi bi-card-checklist me-2"></i>ITEMIZED DEMURRAGE CHARGE BREAKDOWN
                        </h6>
                        <span class="badge ${breakdown.isExceeded ? 'bg-danger' : 'bg-success'} px-3 py-2 fs-6">
                            ${breakdown.isExceeded ? 'CHARGEABLE EXCESS INCURRED' : 'ZERO DEMURRAGE (FREE TIME VALID)'}
                        </span>
                    </div>

                    <div class="row g-3 text-center">
                        <div class="col-sm-6 col-md-3">
                            <div class="p-3 bg-white rounded-3 shadow-sm">
                                <div class="text-muted small fw-bold">TOTAL OCCUPANCY</div>
                                <h4 class="fw-bold text-navy mt-1 mb-0">${breakdown.actualHours} Hours</h4>
                                <div class="small text-muted">Arrival &rarr; Departure</div>
                            </div>
                        </div>
                        <div class="col-sm-6 col-md-3">
                            <div class="p-3 bg-white rounded-3 shadow-sm">
                                <div class="text-muted small fw-bold">PERMITTED FREE TIME</div>
                                <h4 class="fw-bold text-success mt-1 mb-0">${breakdown.permittedFreeHours} Hours</h4>
                                <div class="small text-muted">Standard Free Dwell</div>
                            </div>
                        </div>
                        <div class="col-sm-6 col-md-3">
                            <div class="p-3 bg-white rounded-3 shadow-sm">
                                <div class="text-muted small fw-bold">CHARGEABLE HOURS</div>
                                <h4 class="fw-bold ${breakdown.isExceeded ? 'text-danger' : 'text-secondary'} mt-1 mb-0">
                                    ${breakdown.chargeableHours} Hours
                                </h4>
                                <div class="small text-muted">Actual - Free Hours</div>
                            </div>
                        </div>
                        <div class="col-sm-6 col-md-3">
                            <div class="p-3 bg-white rounded-3 shadow-sm">
                                <div class="text-muted small fw-bold">TOTAL DEMURRAGE FEE</div>
                                <h4 class="fw-bold ${breakdown.isExceeded ? 'text-danger' : 'text-success'} mt-1 mb-0">
                                    ₹<fmt:formatNumber value="${breakdown.demurrageAmount}" pattern="#,##0.00" />
                                </h4>
                                <div class="small text-muted">@ ₹${breakdown.hourlyRate} / hour</div>
                            </div>
                        </div>
                    </div>
                </div>
            </c:if>
        </div>
    </div>

    <!-- Finalized Demurrage Charges Record Ledger Table -->
    <div class="card border-0 shadow-sm rounded-3 bg-white">
        <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
            <div>
                <h5 class="fw-bold text-navy mb-0">Recorded Demurrage Charges (${charges.size()})</h5>
                <div class="text-muted small">Official demurrage calculations stored in MySQL upon wagon departure</div>
            </div>
            <div style="min-width: 250px;">
                <input type="text" class="form-control form-control-sm table-search-input" data-table-id="chargesTable" placeholder="Search by wagon, station...">
            </div>
        </div>

        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" id="chargesTable">
                    <thead class="table-light">
                        <tr>
                            <th>CHARGE #</th>
                            <th>WAGON NUMBER</th>
                            <th>STATION YARD</th>
                            <th>ARRIVAL TIME</th>
                            <th>DEPARTURE TIME</th>
                            <th>ACTUAL DWELL</th>
                            <th>FREE TIME</th>
                            <th>CHARGEABLE</th>
                            <th>RATE / HR</th>
                            <th>TOTAL AMOUNT</th>
                            <th class="text-end pe-4">BILLING</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty charges}">
                                <c:forEach var="c" items="${charges}">
                                    <tr>
                                        <td class="text-muted fw-bold">#${c.chargeId}</td>
                                        <td class="fw-bold text-navy">
                                            <a href="${pageContext.request.contextPath}/wagons/track?wagonNumber=${c.wagonNumber}" class="text-decoration-none">
                                                ${c.wagonNumber}
                                            </a>
                                            <div class="small text-muted">${c.wagonType}</div>
                                        </td>
                                        <td>
                                            <span class="badge bg-navy">${c.stationCode}</span>
                                            <div class="small text-muted">${c.stationName}</div>
                                        </td>
                                        <td class="small">${c.arrivalTime}</td>
                                        <td class="small">${c.departureTime}</td>
                                        <td class="fw-semibold">${c.actualHours} hrs</td>
                                        <td class="text-success">${c.permittedFreeHours} hrs</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${c.chargeableHours > 0}">
                                                    <span class="badge bg-danger">${c.chargeableHours} hrs</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-light text-secondary border">0.00 hrs</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>₹${c.hourlyRate}</td>
                                        <td class="fw-bold ${c.demurrageAmount > 0 ? 'text-danger' : 'text-success'}">
                                            ₹<fmt:formatNumber value="${c.demurrageAmount}" pattern="#,##0.00" />
                                        </td>
                                        <td class="text-end pe-4">
                                            <c:choose>
                                                <c:when test="${billedChargeIds.contains(c.chargeId)}">
                                                    <span class="badge bg-success">
                                                        <i class="bi bi-check-all me-1"></i>Invoiced
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="${pageContext.request.contextPath}/invoices/create?chargeId=${c.chargeId}" class="btn btn-navy btn-sm">
                                                        <i class="bi bi-file-earmark-plus me-1"></i>Generate Invoice
                                                    </a>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="11" class="text-center py-4 text-muted">No demurrage charges recorded yet.</td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
