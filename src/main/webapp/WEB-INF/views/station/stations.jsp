<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Station Management - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Railway Station Management</h3>
            <p class="text-muted small mb-0">Configure freight handling terminals, goods yards, and junction sidings</p>
        </div>
        <div>
            <button class="btn btn-navy" data-bs-toggle="modal" data-bs-target="#addStationModal">
                <i class="bi bi-plus-lg me-1"></i>Register New Station
            </button>
        </div>
    </div>

    <!-- Alert Messages -->
    <c:if test="${not empty sessionScope.successMessage}">
        <div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i>${sessionScope.successMessage}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="successMessage" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.errorMessage}">
        <div class="alert alert-danger alert-dismissible fade show shadow-sm" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>${sessionScope.errorMessage}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="errorMessage" scope="session" />
    </c:if>

    <!-- Stations Card -->
    <div class="card border-0 shadow-sm rounded-3 bg-white">
        <div class="card-header bg-white border-bottom py-3 px-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <h5 class="fw-bold text-navy mb-0">Registered Stations (${stations.size()})</h5>
                <div class="text-muted small">All active railway network freight yards</div>
            </div>
            <div style="min-width: 260px;">
                <div class="input-group input-group-sm">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-search"></i></span>
                    <input type="text" class="form-control border-start-0 table-search-input" data-table-id="stationsTable" placeholder="Search station code, name, city...">
                </div>
            </div>
        </div>

        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" id="stationsTable">
                    <thead class="table-light">
                        <tr>
                            <th style="width: 120px;">STATION CODE</th>
                            <th>STATION NAME</th>
                            <th>LOCATION (CITY/STATE)</th>
                            <th>DIVISION</th>
                            <th>RAILWAY ZONE</th>
                            <th class="text-end pe-4" style="width: 140px;">ACTIONS</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty stations}">
                                <c:forEach var="s" items="${stations}">
                                    <tr>
                                        <td>
                                            <span class="badge bg-navy px-3 py-2 fs-6 fw-bold letter-spacing-1">
                                                ${s.stationCode}
                                            </span>
                                        </td>
                                        <td class="fw-bold text-navy">
                                            <i class="bi bi-building me-1 text-primary"></i>${s.stationName}
                                        </td>
                                        <td>${s.location}</td>
                                        <td><span class="badge bg-light text-secondary border">${s.division}</span></td>
                                        <td class="small text-muted">${s.zone}</td>
                                        <td class="text-end pe-4">
                                            <button class="btn btn-outline-secondary btn-sm me-1" 
                                                    title="Edit Station"
                                                    onclick="openEditModal('${s.stationId}', '${s.stationCode}', '${s.stationName}', '${s.location}', '${s.division}', '${s.zone}')">
                                                <i class="bi bi-pencil-square"></i>
                                            </button>
                                            <button class="btn btn-outline-danger btn-sm" 
                                                    title="Delete Station"
                                                    onclick="confirmDeleteStation('${s.stationId}', '${s.stationCode}')">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="6" class="text-center py-4 text-muted">No stations registered yet.</td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

</div>

<!-- Modal: Add Station -->
<div class="modal fade" id="addStationModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-navy text-white">
                <h5 class="modal-title fw-bold"><i class="bi bi-plus-circle me-2"></i>Register New Station</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/stations" method="post">
                <input type="hidden" name="action" value="add">
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">STATION CODE (UNIQUE)</label>
                        <input type="text" name="stationCode" class="form-control text-uppercase" placeholder="e.g. NDLS, HWH, CSMT" maxlength="10" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">STATION NAME</label>
                        <input type="text" name="stationName" class="form-control" placeholder="e.g. New Delhi Freight Yard" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">LOCATION / CITY</label>
                        <input type="text" name="location" class="form-control" placeholder="e.g. New Delhi, Delhi" required>
                    </div>
                    <div class="row g-2 mb-3">
                        <div class="col-md-6">
                            <label class="form-label small fw-bold text-muted">DIVISION</label>
                            <input type="text" name="division" class="form-control" placeholder="e.g. Delhi" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label small fw-bold text-muted">RAILWAY ZONE</label>
                            <input type="text" name="zone" class="form-control" placeholder="e.g. Northern Railway (NR)" required>
                        </div>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-navy"><i class="bi bi-check-lg me-1"></i>Save Station</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal: Edit Station -->
<div class="modal fade" id="editStationModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-navy text-white">
                <h5 class="modal-title fw-bold"><i class="bi bi-pencil-square me-2"></i>Update Station Details</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/stations" method="post">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="stationId" id="editStationId">
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">STATION CODE</label>
                        <input type="text" name="stationCode" id="editStationCode" class="form-control text-uppercase" maxlength="10" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">STATION NAME</label>
                        <input type="text" name="stationName" id="editStationName" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">LOCATION / CITY</label>
                        <input type="text" name="location" id="editLocation" class="form-control" required>
                    </div>
                    <div class="row g-2 mb-3">
                        <div class="col-md-6">
                            <label class="form-label small fw-bold text-muted">DIVISION</label>
                            <input type="text" name="division" id="editDivision" class="form-control" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label small fw-bold text-muted">RAILWAY ZONE</label>
                            <input type="text" name="zone" id="editZone" class="form-control" required>
                        </div>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary"><i class="bi bi-save me-1"></i>Update Station</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Hidden Delete Form -->
<form id="deleteStationForm" action="${pageContext.request.contextPath}/admin/stations" method="post" style="display: none;">
    <input type="hidden" name="action" value="delete">
    <input type="hidden" name="stationId" id="deleteStationId">
</form>

<script>
    function openEditModal(id, code, name, location, division, zone) {
        document.getElementById('editStationId').value = id;
        document.getElementById('editStationCode').value = code;
        document.getElementById('editStationName').value = name;
        document.getElementById('editLocation').value = location;
        document.getElementById('editDivision').value = division;
        document.getElementById('editZone').value = zone;
        new bootstrap.Modal(document.getElementById('editStationModal')).show();
    }

    function confirmDeleteStation(id, code) {
        if (confirm("Are you sure you want to delete station '" + code + "'? This operation cannot be undone.")) {
            document.getElementById('deleteStationId').value = id;
            document.getElementById('deleteStationForm').submit();
        }
    }
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
