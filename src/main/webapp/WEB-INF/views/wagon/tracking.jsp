<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Wagon Tracking &amp; Dwell Monitor - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Live Wagon Tracking &amp; Movement History</h3>
            <p class="text-muted small mb-0">Search rolling stock by wagon identifier to inspect terminal dwell time and journey audit log</p>
        </div>
    </div>

    <!-- Search Box Card -->
    <div class="card border-0 shadow-sm rounded-3 mb-4 bg-white">
        <div class="card-body p-4">
            <form action="${pageContext.request.contextPath}/wagons/track" method="get" class="row g-2 align-items-center">
                <div class="col-md-7 col-lg-8">
                    <label class="form-label small fw-bold text-muted">ENTER WAGON NUMBER OR SELECT FROM FLEET</label>
                    <div class="input-group">
                        <span class="input-group-text bg-light text-muted"><i class="bi bi-search"></i></span>
                        <input type="text" 
                               name="wagonNumber" 
                               class="form-control text-uppercase" 
                               placeholder="e.g. BOXN-70492, BCNA-51209, BTPN-30421" 
                               value="${searchedNumber != null ? searchedNumber : ''}" 
                               list="wagonListDatalist"
                               required>
                        <datalist id="wagonListDatalist">
                            <c:forEach var="w" items="${wagonsList}">
                                <option value="${w.wagonNumber}">${w.wagonType} - ${w.status} (${w.currentStationCode != null ? w.currentStationCode : 'In Transit'})</option>
                            </c:forEach>
                        </datalist>
                    </div>
                </div>
                <div class="col-md-5 col-lg-4 d-grid pt-md-4">
                    <button type="submit" class="btn btn-navy">
                        <i class="bi bi-geo-alt-fill me-1"></i>Track Wagon Now
                    </button>
                </div>
            </form>
        </div>
    </div>

    <!-- Error Alert -->
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger shadow-sm rounded-3 mb-4">
            <i class="bi bi-exclamation-circle-fill me-2"></i>${errorMessage}
        </div>
    </c:if>

    <!-- Searched Wagon Profile Section -->
    <c:if test="${not empty report}">
        <!-- Top Wagon Info Banner -->
        <div class="card border-0 shadow-sm rounded-3 mb-4 bg-white overflow-hidden">
            <div class="card-body p-4">
                <div class="row align-items-center">
                    <div class="col-md-3 border-end">
                        <div class="small text-muted fw-bold">WAGON IDENTIFIER</div>
                        <h2 class="fw-bold text-navy mb-1">${report.wagon.wagonNumber}</h2>
                        <span class="badge bg-light text-dark border">${report.wagon.wagonType}</span>
                    </div>
                    <div class="col-md-3 border-end">
                        <div class="small text-muted fw-bold">CURRENT STATUS</div>
                        <div class="mt-1">
                            <c:choose>
                                <c:when test="${report.wagon.status == 'Available'}">
                                    <span class="badge badge-available px-3 py-2 fs-6">Available</span>
                                </c:when>
                                <c:when test="${report.wagon.status == 'At Station'}">
                                    <span class="badge badge-at-station px-3 py-2 fs-6">At Station</span>
                                </c:when>
                                <c:when test="${report.wagon.status == 'In Transit'}">
                                    <span class="badge badge-in-transit px-3 py-2 fs-6">In Transit</span>
                                </c:when>
                                <c:when test="${report.wagon.status == 'Under Loading'}">
                                    <span class="badge badge-loading px-3 py-2 fs-6">Under Loading</span>
                                </c:when>
                                <c:when test="${report.wagon.status == 'Under Unloading'}">
                                    <span class="badge badge-unloading px-3 py-2 fs-6">Under Unloading</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-secondary px-3 py-2 fs-6">${report.wagon.status}</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="small text-muted mt-1">Capacity: ${report.wagon.capacityTonnes} MT</div>
                    </div>
                    <div class="col-md-3 border-end">
                        <div class="small text-muted fw-bold">CURRENT LOCATION</div>
                        <h4 class="fw-bold text-navy mt-1 mb-0">
                            <c:choose>
                                <c:when test="${report.wagon.currentStationCode != null}">
                                    ${report.wagon.currentStationCode}
                                </c:when>
                                <c:otherwise>
                                    <span class="text-primary">Mainline Track</span>
                                </c:otherwise>
                            </c:choose>
                        </h4>
                        <div class="small text-muted">${report.wagon.currentStationName != null ? report.wagon.currentStationName : 'In Transit between stations'}</div>
                    </div>
                    <div class="col-md-3">
                        <div class="small text-muted fw-bold">DEMURRAGE TARIFF</div>
                        <div class="fw-bold text-navy mt-1">
                            Free Hours: <span class="text-primary">${report.demurrageRate.freeHours} hrs</span>
                        </div>
                        <div class="small text-muted">Hourly Rate: ₹${report.demurrageRate.hourlyRate} / hour</div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Active Dwell Status Card (If Wagon is currently at a station) -->
        <c:if test="${report.activeMovement != null && report.activeMovement.arrivalTime != null && report.activeMovement.departureTime == null}">
            <div class="card ${report.isOverdue ? 'border-danger' : 'border-0'} shadow-sm rounded-3 mb-4 bg-white">
                <div class="card-header ${report.isOverdue ? 'bg-danger text-white' : 'bg-light text-navy'} py-3 px-4 d-flex justify-content-between align-items-center">
                    <div>
                        <h5 class="fw-bold mb-0">
                            <i class="bi bi-clock-history me-2"></i>Active Dwell Timer at ${report.activeMovement.destinationStationCode}
                        </h5>
                        <div class="${report.isOverdue ? 'text-white-50' : 'text-muted'} small">
                            Arrived on ${report.activeMovement.arrivalTime}
                        </div>
                    </div>
                    <div>
                        <c:choose>
                            <c:when test="${report.isOverdue}">
                                <span class="badge bg-white text-danger fw-bold fs-6">FREE TIME EXCEEDED</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-success fw-semibold">Within Free Time</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="card-body p-4">
                    <div class="row align-items-center text-center">
                        <div class="col-md-4">
                            <div class="text-muted small fw-bold">ELAPSED DWELL TIME</div>
                            <h2 class="fw-bold ${report.isOverdue ? 'text-danger' : 'text-navy'} mb-0">
                                ${report.currentDwellHours} hrs
                            </h2>
                        </div>
                        <div class="col-md-4 border-start border-end">
                            <div class="text-muted small fw-bold">PERMITTED FREE DWELL</div>
                            <h2 class="fw-bold text-success mb-0">${report.demurrageRate.freeHours} hrs</h2>
                        </div>
                        <div class="col-md-4">
                            <div class="text-muted small fw-bold">EXCESS CHARGEABLE TIME</div>
                            <h2 class="fw-bold ${report.isOverdue ? 'text-danger' : 'text-muted'} mb-0">
                                <c:choose>
                                    <c:when test="${report.isOverdue}">
                                        <fmt:formatNumber value="${report.currentDwellHours - report.demurrageRate.freeHours.doubleValue()}" pattern="#0.0" /> hrs
                                    </c:when>
                                    <c:otherwise>0.0 hrs</c:otherwise>
                                </c:choose>
                            </h2>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <!-- Movement History Timeline Table -->
        <div class="card border-0 shadow-sm rounded-3 bg-white">
            <div class="card-header bg-white border-bottom py-3 px-4">
                <h5 class="fw-bold text-navy mb-0">Movement Audit Trail (${report.movementHistory.size()})</h5>
                <div class="text-muted small">Historical journey logs, arrivals, departures and remarks</div>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>#</th>
                                <th>ORIGIN STATION</th>
                                <th>DESTINATION STATION</th>
                                <th>ARRIVAL TIMESTAMP</th>
                                <th>DEPARTURE TIMESTAMP</th>
                                <th>JOURNEY STATUS</th>
                                <th>LOGGED BY</th>
                                <th>REMARKS</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty report.movementHistory}">
                                    <c:forEach var="m" items="${report.movementHistory}">
                                        <tr>
                                            <td class="text-muted">${m.movementId}</td>
                                            <td>
                                                <span class="badge bg-navy me-1">${m.sourceStationCode}</span>
                                                <span class="small">${m.sourceStationName}</span>
                                            </td>
                                            <td>
                                                <span class="badge bg-primary me-1">${m.destinationStationCode}</span>
                                                <span class="small">${m.destinationStationName}</span>
                                            </td>
                                            <td class="small">${m.arrivalTime != null ? m.arrivalTime : '<span class="text-muted">En route</span>'}</td>
                                            <td class="small">${m.departureTime != null ? m.departureTime : '<span class="badge bg-warning text-dark">Dwelling</span>'}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${m.status == 'ARRIVED'}"><span class="badge bg-warning text-dark">At Station</span></c:when>
                                                    <c:when test="${m.status == 'DEPARTED'}"><span class="badge bg-success">Completed</span></c:when>
                                                    <c:otherwise><span class="badge bg-info text-dark">In Transit</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="small text-muted">${m.operatorName != null ? m.operatorName : 'System'}</td>
                                            <td class="small">${m.remarks}</td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="8" class="text-center py-4 text-muted">No movement history recorded for this wagon yet.</td>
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
