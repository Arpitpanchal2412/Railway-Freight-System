<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Departure Registry &amp; Demurrage Release - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Yard Departure &amp; Demurrage Release Registry</h3>
            <p class="text-muted small mb-0">Record departure timestamp. Closing dwell time triggers automated demurrage calculation engine.</p>
        </div>
        <div>
            <a href="${pageContext.request.contextPath}/operator/arrivals" class="btn btn-outline-primary btn-sm me-2">
                <i class="bi bi-arrow-down-left-square me-1"></i>Record Arrival
            </a>
            <a href="${pageContext.request.contextPath}/invoices" class="btn btn-navy btn-sm">
                <i class="bi bi-receipt me-1"></i>View All Invoices
            </a>
        </div>
    </div>

    <!-- Alert Messages -->
    <c:if test="${not empty sessionScope.successMessage}">
        <div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
            <div class="d-flex align-items-center justify-content-between">
                <div>
                    <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                    <strong>${sessionScope.successMessage}</strong>
                </div>
                <c:if test="${not empty sessionScope.generatedChargeId}">
                    <!-- <a href="${pageContext.request.contextPath}/invoices/create?chargeId=${sessionScope.generatedChargeId}" class="btn btn-sm btn-dark">
                        <i class="bi bi-file-earmark-plus me-1"></i>Generate Tax Invoice
                    </a> --><a href="${pageContext.request.contextPath}/invoices?action=create&chargeId=${sessionScope.generatedChargeId}" class="btn btn-sm btn-dark"></a>
                </c:if>
            </div>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="successMessage" scope="session" />
        <c:remove var="generatedChargeId" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.errorMessage}">
        <div class="alert alert-danger alert-dismissible fade show shadow-sm" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>${sessionScope.errorMessage}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="errorMessage" scope="session" />
    </c:if>

    <div class="row g-4 mb-4">
        <!-- 1. Form: Record Departure -->
        <div class="col-lg-5">
            <div class="card border-0 shadow-sm rounded-3 bg-white h-100">
                <div class="card-header bg-navy text-white py-3 px-4">
                    <h5 class="fw-bold mb-0">
                        <i class="bi bi-arrow-up-right-square-fill text-warning me-2"></i>Record Wagon Departure
                    </h5>
                    <div class="text-white-50 small">Finalize dwell duration and calculate demurrage</div>
                </div>
                <div class="card-body p-4">
                    <c:choose>
                        <c:when test="${not empty dwellingMovements}">
                            <form action="${pageContext.request.contextPath}/operator/departures" method="post" id="departureForm">
                                <input type="hidden" name="action" value="depart">

                                <div class="mb-3">
                                    <label class="form-label small fw-bold text-muted">SELECT DWELLING WAGON (AT STATION)</label>
                                    <select name="movementId" id="movementSelect" class="form-select" onchange="updateSelectedInfo(this)" required>
                                        <option value="">-- Choose Dwelling Wagon --</option>
                                        <c:forEach var="m" items="${dwellingMovements}">
                                            <option value="${m.movementId}" 
                                                    data-wagon="${m.wagonNumber}"
                                                    data-type="${m.wagonType}"
                                                    data-station="${m.destinationStationCode} - ${m.destinationStationName}"
                                                    data-arrival="${m.arrivalTime}"
                                                    ${(selectedMovement != null && selectedMovement.movementId == m.movementId) ? 'selected' : ''}>
                                                ${m.wagonNumber} (${m.wagonType}) @ ${m.destinationStationCode} [Arrived: ${m.arrivalTime}]
                                            </option>
                                        </c:forEach>
                                    </select>
                                    <div class="form-text text-danger small">
                                        <i class="bi bi-shield-lock-fill me-1"></i>Enforced: Departure is only permitted for arrived wagons.
                                    </div>
                                </div>

                                <!-- Dynamic Arrival Preview Badge -->
                                <div class="card bg-light border-0 p-3 mb-3 rounded-3" id="arrivalPreviewBox" style="display: none;">
                                    <div class="small text-muted fw-bold">RECORDED ARRIVAL TIMESTAMP:</div>
                                    <div class="fw-bold text-navy fs-6" id="previewArrivalTime">-</div>
                                    <div class="small text-muted" id="previewStationName">-</div>
                                </div>

                                <div class="mb-3">
                                    <label class="form-label small fw-bold text-muted">DEPARTURE TIMESTAMP (DATE &amp; TIME)</label>
                                    <input type="datetime-local" name="departureTime" class="form-control" id="departureDateTimeInput" value="${nowDateTime}" required>
                                    <div class="form-text">Must be equal to or later than recorded arrival time.</div>
                                </div>

                                <div class="mb-4">
                                    <label class="form-label small fw-bold text-muted">DEPARTURE REMARKS</label>
                                    <textarea name="remarks" class="form-control" rows="2" placeholder="e.g. Unloading completed, brake inspection done, train cleared for departure."></textarea>
                                </div>

                                <button type="submit" class="btn btn-navy w-100 py-2 fw-semibold">
                                    <i class="bi bi-calculator-fill text-warning me-1"></i>Log Departure &amp; Compute Demurrage
                                </button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <div class="text-center py-5 text-muted">
                                <i class="bi bi-check2-circle display-4 text-success mb-3 d-block"></i>
                                <h6>No Wagons Currently Dwelling at Stations</h6>
                                <p class="small">All arriving wagons have either completed departure or are in transit.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <!-- 2. Active Dwelling Wagons Reference Table -->
        <div class="col-lg-7">
            <div class="card border-0 shadow-sm rounded-3 bg-white h-100">
                <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
                    <div>
                        <h5 class="fw-bold text-navy mb-0">Active Dwelling Wagons (${dwellingMovements.size()})</h5>
                        <div class="text-muted small">Wagons currently staged at terminal yards</div>
                    </div>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>WAGON #</th>
                                    <th>STATION YARD</th>
                                    <th>ARRIVAL TIME</th>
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
                                                    <div class="small text-muted">${m.wagonType}</div>
                                                </td>
                                                <td>
                                                    <span class="badge bg-navy">${m.destinationStationCode}</span>
                                                    <div class="small text-muted">${m.destinationStationName}</div>
                                                </td>
                                                <td class="small text-muted">${m.arrivalTime}</td>
                                                <td>
                                                    <button type="button" class="btn btn-outline-primary btn-sm" 
                                                            onclick="selectMovementForDeparture('${m.movementId}')">
                                                        <i class="bi bi-arrow-right-circle me-1"></i>Select
                                                    </button>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr>
                                            <td colspan="4" class="text-center py-4 text-muted">
                                                No dwelling wagons at present.
                                            </td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>

</div>

<script>
    function updateSelectedInfo(selectElement) {
        const option = selectElement.options[selectElement.selectedIndex];
        const previewBox = document.getElementById('arrivalPreviewBox');
        if (option && option.value) {
            document.getElementById('previewArrivalTime').innerText = option.getAttribute('data-arrival');
            document.getElementById('previewStationName').innerText = option.getAttribute('data-station');
            previewBox.style.display = 'block';
        } else {
            previewBox.style.display = 'none';
        }
    }

    function selectMovementForDeparture(id) {
        const sel = document.getElementById('movementSelect');
        if (sel) {
            sel.value = id;
            updateSelectedInfo(sel);
            sel.scrollIntoView({ behavior: 'smooth' });
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        const sel = document.getElementById('movementSelect');
        if (sel && sel.value) {
            updateSelectedInfo(sel);
        }
    });
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
