<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Wagon Management - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Freight Wagon Fleet Management</h3>
            <p class="text-muted small mb-0">Register, inspect rolling stock inventory, and monitor wagon physical status</p>
        </div>
        <div>
            <button class="btn btn-navy" data-bs-toggle="modal" data-bs-target="#addWagonModal">
                <i class="bi bi-plus-lg me-1"></i>Register New Wagon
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

    <!-- Top Status Summary Counters -->
    <div class="row g-2 mb-4">
        <div class="col">
            <div class="card border-0 shadow-sm p-3 bg-white text-center rounded-3">
                <div class="small text-muted fw-bold">TOTAL FLEET</div>
                <h4 class="fw-bold text-navy mb-0">${totalCount}</h4>
            </div>
        </div>
        <div class="col">
            <div class="card border-0 shadow-sm p-3 bg-white text-center rounded-3">
                <div class="small text-success fw-bold">AVAILABLE</div>
                <h4 class="fw-bold text-success mb-0">${availableCount}</h4>
            </div>
        </div>
        <div class="col">
            <div class="card border-0 shadow-sm p-3 bg-white text-center rounded-3">
                <div class="small text-warning fw-bold">AT STATION</div>
                <h4 class="fw-bold text-warning mb-0">${atStationCount}</h4>
            </div>
        </div>
        <div class="col">
            <div class="card border-0 shadow-sm p-3 bg-white text-center rounded-3">
                <div class="small text-primary fw-bold">IN TRANSIT</div>
                <h4 class="fw-bold text-primary mb-0">${inTransitCount}</h4>
            </div>
        </div>
        <div class="col">
            <div class="card border-0 shadow-sm p-3 bg-white text-center rounded-3">
                <div class="small text-info fw-bold">LOADING / UNLOADING</div>
                <h4 class="fw-bold text-info mb-0">${loadingCount}</h4>
            </div>
        </div>
    </div>

    <!-- Wagon Inventory Card -->
    <div class="card border-0 shadow-sm rounded-3 bg-white">
        <div class="card-header bg-white border-bottom py-3 px-4">
            <div class="row g-3 align-items-center">
                <div class="col-md-4">
                    <h5 class="fw-bold text-navy mb-0">Registered Wagons (${wagons.size()})</h5>
                    <div class="text-muted small">Active freight wagons in railway network</div>
                </div>
                <!-- Status Filter & Search Form -->
                <div class="col-md-8">
                    <form action="${pageContext.request.contextPath}/admin/wagons" method="get" class="row g-2 justify-content-md-end">
                        <div class="col-auto">
                            <select name="status" class="form-select form-select-sm" onchange="this.form.submit()">
                                <option value="ALL" ${selectedStatus == 'ALL' ? 'selected' : ''}>All Statuses</option>
                                <option value="Available" ${selectedStatus == 'Available' ? 'selected' : ''}>Available</option>
                                <option value="At Station" ${selectedStatus == 'At Station' ? 'selected' : ''}>At Station</option>
                                <option value="In Transit" ${selectedStatus == 'In Transit' ? 'selected' : ''}>In Transit</option>
                                <option value="Under Loading" ${selectedStatus == 'Under Loading' ? 'selected' : ''}>Under Loading</option>
                                <option value="Under Unloading" ${selectedStatus == 'Under Unloading' ? 'selected' : ''}>Under Unloading</option>
                            </select>
                        </div>
                        <div class="col-auto">
                            <select name="type" class="form-select form-select-sm" onchange="this.form.submit()">
                                <option value="ALL" ${selectedType == 'ALL' ? 'selected' : ''}>All Types</option>
                                <c:forEach var="r" items="${demurrageRates}">
                                    <option value="${r.wagonType}" ${selectedType == r.wagonType ? 'selected' : ''}>${r.wagonType}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-auto">
                            <input type="text" class="form-control form-control-sm table-search-input" data-table-id="wagonsTable" placeholder="Instant Search...">
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" id="wagonsTable">
                    <thead class="table-light">
                        <tr>
                            <th>WAGON NUMBER</th>
                            <th>TYPE</th>
                            <th>CAPACITY (TONNES)</th>
                            <th>CURRENT LOCATION</th>
                            <th>STATUS</th>
                            <th class="text-end pe-4">ACTIONS</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty wagons}">
                                <c:forEach var="w" items="${wagons}">
                                    <tr>
                                        <td class="fw-bold text-navy">
                                            <i class="bi bi-train-front me-2 text-primary"></i>
                                            <a href="${pageContext.request.contextPath}/wagons/track?wagonNumber=${w.wagonNumber}" class="text-decoration-none">
                                                ${w.wagonNumber}
                                            </a>
                                        </td>
                                        <td>
                                            <span class="badge bg-light text-dark border">${w.wagonType}</span>
                                        </td>
                                        <td class="fw-semibold">${w.capacityTonnes} MT</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${w.currentStationCode != null}">
                                                    <span class="badge bg-navy me-1">${w.currentStationCode}</span>
                                                    <span class="small text-muted">${w.currentStationName}</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-light text-secondary border">In Transit (Mainline)</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${w.status == 'Available'}">
                                                    <span class="badge badge-available px-3 py-1">Available</span>
                                                </c:when>
                                                <c:when test="${w.status == 'At Station'}">
                                                    <span class="badge badge-at-station px-3 py-1">At Station</span>
                                                </c:when>
                                                <c:when test="${w.status == 'In Transit'}">
                                                    <span class="badge badge-in-transit px-3 py-1">In Transit</span>
                                                </c:when>
                                                <c:when test="${w.status == 'Under Loading'}">
                                                    <span class="badge badge-loading px-3 py-1">Under Loading</span>
                                                </c:when>
                                                <c:when test="${w.status == 'Under Unloading'}">
                                                    <span class="badge badge-unloading px-3 py-1">Under Unloading</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-secondary px-3 py-1">${w.status}</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end pe-4">
                                            <a href="${pageContext.request.contextPath}/wagons/track?wagonNumber=${w.wagonNumber}" 
                                               class="btn btn-outline-info btn-sm me-1" title="Track Live Movements">
                                                <i class="bi bi-geo-alt"></i>
                                            </a>
                                            <button class="btn btn-outline-secondary btn-sm me-1" 
                                                    title="Edit Wagon"
                                                    onclick="openEditWagonModal('${w.wagonId}', '${w.wagonNumber}', '${w.wagonType}', '${w.capacityTonnes}', '${w.currentStationId}', '${w.status}')">
                                                <i class="bi bi-pencil-square"></i>
                                            </button>
                                            <button class="btn btn-outline-danger btn-sm" 
                                                    title="Delete Wagon"
                                                    onclick="confirmDeleteWagon('${w.wagonId}', '${w.wagonNumber}')">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="6" class="text-center py-4 text-muted">No wagons found matching the filter criteria.</td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

</div>

<!-- Modal: Add Wagon -->
<div class="modal fade" id="addWagonModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-navy text-white">
                <h5 class="modal-title fw-bold"><i class="bi bi-plus-circle me-2"></i>Register New Freight Wagon</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/wagons" method="post">
                <input type="hidden" name="action" value="add">
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">WAGON NUMBER (UNIQUE)</label>
                        <input type="text" name="wagonNumber" class="form-control text-uppercase" placeholder="e.g. BOXN-99401" required>
                        <div class="form-text">Standard Railway Rolling Stock identifier.</div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">WAGON TYPE</label>
                        <select name="wagonType" class="form-select" required>
                            <c:forEach var="r" items="${demurrageRates}">
                                <option value="${r.wagonType}">${r.wagonType} (Free: ${r.freeHours}h, ₹${r.hourlyRate}/h)</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">CAPACITY (METRIC TONNES)</label>
                        <input type="number" step="0.01" min="1" max="150" name="capacityTonnes" class="form-control" placeholder="e.g. 58.81" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">CURRENT STATION / TERMINAL</label>
                        <select name="currentStationId" class="form-select">
                            <option value="-1">-- None (In Transit) --</option>
                            <c:forEach var="stn" items="${stations}">
                                <option value="${stn.stationId}">${stn.stationCode} - ${stn.stationName}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">INITIAL STATUS</label>
                        <select name="status" class="form-select" required>
                            <option value="Available">Available</option>
                            <option value="At Station">At Station</option>
                            <option value="In Transit">In Transit</option>
                            <option value="Under Loading">Under Loading</option>
                            <option value="Under Unloading">Under Unloading</option>
                        </select>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-navy"><i class="bi bi-check-lg me-1"></i>Register Wagon</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal: Edit Wagon -->
<div class="modal fade" id="editWagonModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-navy text-white">
                <h5 class="modal-title fw-bold"><i class="bi bi-pencil-square me-2"></i>Update Wagon Details</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/wagons" method="post">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="wagonId" id="editWagonId">
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">WAGON NUMBER</label>
                        <input type="text" name="wagonNumber" id="editWagonNumber" class="form-control text-uppercase" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">WAGON TYPE</label>
                        <select name="wagonType" id="editWagonType" class="form-select" required>
                            <c:forEach var="r" items="${demurrageRates}">
                                <option value="${r.wagonType}">${r.wagonType}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">CAPACITY (METRIC TONNES)</label>
                        <input type="number" step="0.01" min="1" max="150" name="capacityTonnes" id="editCapacityTonnes" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">CURRENT STATION / TERMINAL</label>
                        <select name="currentStationId" id="editCurrentStationId" class="form-select">
                            <option value="-1">-- None (In Transit) --</option>
                            <c:forEach var="stn" items="${stations}">
                                <option value="${stn.stationId}">${stn.stationCode} - ${stn.stationName}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">STATUS</label>
                        <select name="status" id="editStatus" class="form-select" required>
                            <option value="Available">Available</option>
                            <option value="At Station">At Station</option>
                            <option value="In Transit">In Transit</option>
                            <option value="Under Loading">Under Loading</option>
                            <option value="Under Unloading">Under Unloading</option>
                        </select>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary"><i class="bi bi-save me-1"></i>Update Wagon</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Hidden Delete Form -->
<form id="deleteWagonForm" action="${pageContext.request.contextPath}/admin/wagons" method="post" style="display: none;">
    <input type="hidden" name="action" value="delete">
    <input type="hidden" name="wagonId" id="deleteWagonId">
</form>

<script>
    function openEditWagonModal(id, number, type, capacity, stationId, status) {
        document.getElementById('editWagonId').value = id;
        document.getElementById('editWagonNumber').value = number;
        document.getElementById('editWagonType').value = type;
        document.getElementById('editCapacityTonnes').value = capacity;
        document.getElementById('editCurrentStationId').value = (stationId && stationId !== 'null' && stationId > 0) ? stationId : '-1';
        document.getElementById('editStatus').value = status;
        new bootstrap.Modal(document.getElementById('editWagonModal')).show();
    }

    function confirmDeleteWagon(id, number) {
        if (confirm("Are you sure you want to delete wagon '" + number + "'? This operation cannot be undone.")) {
            document.getElementById('deleteWagonId').value = id;
            document.getElementById('deleteWagonForm').submit();
        }
    }
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
