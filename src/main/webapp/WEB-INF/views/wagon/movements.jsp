<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Wagon Movement History - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Freight Wagon Movement History</h3>
            <p class="text-muted small mb-0">Complete historical dispatch and arrival audit logs across all railway divisions</p>
        </div>
        <div>
            <a href="${pageContext.request.contextPath}/operator/arrivals" class="btn btn-outline-primary btn-sm me-2">
                <i class="bi bi-arrow-down-left-square me-1"></i>Arrival Registry
            </a>
            <a href="${pageContext.request.contextPath}/operator/departures" class="btn btn-navy btn-sm">
                <i class="bi bi-arrow-up-right-square me-1"></i>Departure Registry
            </a>
        </div>
    </div>

    <!-- Movement Records Card -->
    <div class="card border-0 shadow-sm rounded-3 bg-white">
        <div class="card-header bg-white border-bottom py-3 px-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <h5 class="fw-bold text-navy mb-0">Movement Logs (${movements.size()})</h5>
                <div class="text-muted small">Recorded wagon transits, siding dwell times, and destination arrivals</div>
            </div>
            <div style="min-width: 280px;">
                <input type="text" class="form-control form-control-sm table-search-input" data-table-id="movementsTable" placeholder="Filter by wagon, station code, route...">
            </div>
        </div>

        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" id="movementsTable">
                    <thead class="table-light">
                        <tr>
                            <th>MOVEMENT #</th>
                            <th>WAGON NUMBER</th>
                            <th>TYPE</th>
                            <th>ORIGIN</th>
                            <th>DESTINATION</th>
                            <th>ARRIVAL TIME</th>
                            <th>DEPARTURE TIME</th>
                            <th>STATUS</th>
                            <th>OPERATOR</th>
                            <th>ACTION</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty movements}">
                                <c:forEach var="m" items="${movements}">
                                    <tr>
                                        <td class="text-muted fw-semibold">#${m.movementId}</td>
                                        <td class="fw-bold text-navy">
                                            <i class="bi bi-train-front me-1 text-primary"></i>
                                            <a href="${pageContext.request.contextPath}/wagons/track?wagonNumber=${m.wagonNumber}" class="text-decoration-none">
                                                ${m.wagonNumber}
                                            </a>
                                        </td>
                                        <td><span class="badge bg-light text-dark border">${m.wagonType}</span></td>
                                        <td>
                                            <span class="badge bg-navy me-1">${m.sourceStationCode}</span>
                                            <span class="small text-muted">${m.sourceStationName}</span>
                                        </td>
                                        <td>
                                            <span class="badge bg-primary me-1">${m.destinationStationCode}</span>
                                            <span class="small text-muted">${m.destinationStationName}</span>
                                        </td>
                                        <td class="small">${m.arrivalTime != null ? m.arrivalTime : '<span class="text-muted">In transit</span>'}</td>
                                        <td class="small">${m.departureTime != null ? m.departureTime : '<span class="badge bg-warning text-dark">Active Dwell</span>'}</td>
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
                                        <td class="small text-muted">${m.operatorName != null ? m.operatorName : 'Control Office'}</td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/wagons/track?wagonNumber=${m.wagonNumber}" class="btn btn-outline-info btn-sm" title="Track Live Status">
                                                <i class="bi bi-eye"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="10" class="text-center py-4 text-muted">No movement records found.</td>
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
