<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Arrival &amp; Dispatch Registry - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Yard Arrival &amp; Route Dispatch Registry</h3>
            <p class="text-muted small mb-0">Record incoming wagon arrival timestamps to initialize permitted dwell time clock</p>
        </div>
        <div>
            <a href="${pageContext.request.contextPath}/operator/departures" class="btn btn-outline-primary btn-sm">
                <i class="bi bi-arrow-up-right-square me-1"></i>Go to Departure Registry
            </a>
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

    <div class="row g-4 mb-4">
        <!-- 1. Form: Record Wagon Arrival -->
        <div class="col-lg-6">
            <div class="card border-0 shadow-sm rounded-3 bg-white h-100">
                <div class="card-header bg-white border-bottom py-3 px-4">
                    <h5 class="fw-bold text-navy mb-0">
                        <i class="bi bi-arrow-down-left-square-fill text-success me-2"></i>Record Wagon Arrival
                    </h5>
                    <div class="text-muted small">Log arrival timestamp when wagon enters terminal yard siding</div>
                </div>
                <div class="card-body p-4">
                    <c:choose>
                        <c:when test="${not empty inTransitMovements}">
                            <form action="${pageContext.request.contextPath}/operator/arrivals" method="post">
                                <input type="hidden" name="action" value="arrive">

                                <div class="mb-3">
                                    <label class="form-label small fw-bold text-muted">SELECT IN-TRANSIT WAGON MOVEMENT</label>
                                    <select name="movementId" class="form-select" required>
                                        <option value="">-- Select Incoming Wagon --</option>
                                        <c:forEach var="m" items="${inTransitMovements}">
                                            <option value="${m.movementId}">
                                                ${m.wagonNumber} (${m.wagonType}) : ${m.sourceStationCode} &rarr; ${m.destinationStationCode}
                                            </option>
                                        </c:forEach>
                                    </select>
                                    <div class="form-text">Selecting movement marks wagon as arrived at its destination terminal.</div>
                                </div>

                                <div class="mb-3">
                                    <label class="form-label small fw-bold text-muted">ARRIVAL TIMESTAMP (DATE &amp; TIME)</label>
                                    <input type="datetime-local" name="arrivalTime" class="form-control" id="arrivalDateTimeInput" required>
                                    <div class="form-text">Defaults to current time. Accurate timestamp is critical for dwell calculation.</div>
                                </div>

                                <div class="mb-3">
                                    <label class="form-label small fw-bold text-muted">YARD OPERATIONAL STATE</label>
                                    <select name="status" class="form-select" required>
                                        <option value="At Station">At Station (General Dwell / Siding Staging)</option>
                                        <option value="Under Loading">Under Loading (Cargo Placement)</option>
                                        <option value="Under Unloading">Under Unloading (Freight Discharge)</option>
                                    </select>
                                </div>

                                <div class="mb-4">
                                    <label class="form-label small fw-bold text-muted">OPERATOR REMARKS</label>
                                    <textarea name="remarks" class="form-control" rows="2" placeholder="e.g. Siding Line 4, cargo rake placement completed without damage."></textarea>
                                </div>

                                <button type="submit" class="btn btn-success w-100 py-2 fw-semibold">
                                    <i class="bi bi-check-circle me-1"></i>Confirm Arrival &amp; Start Free Dwell Time
                                </button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <div class="text-center py-5 text-muted">
                                <i class="bi bi-check2-all display-4 text-success mb-3 d-block"></i>
                                <h6>No Wagons Currently In Transit</h6>
                                <p class="small">All registered wagons have arrived or are available at terminal sidings.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <!-- 2. Form: Dispatch Wagon onto New Route -->
        <div class="col-lg-6">
            <div class="card border-0 shadow-sm rounded-3 bg-white h-100">
                <div class="card-header bg-white border-bottom py-3 px-4">
                    <h5 class="fw-bold text-navy mb-0">
                        <i class="bi bi-send-fill text-primary me-2"></i>Dispatch Available Wagon
                    </h5>
                    <div class="text-muted small">Initiate journey for an available wagon towards a destination yard</div>
                </div>
                <div class="card-body p-4">
                    <c:choose>
                        <c:when test="${not empty availableWagons}">
                            <form action="${pageContext.request.contextPath}/operator/arrivals" method="post">
                                <input type="hidden" name="action" value="dispatch">

                                <div class="mb-3">
                                    <label class="form-label small fw-bold text-muted">SELECT AVAILABLE WAGON</label>
                                    <select name="wagonId" class="form-select" required>
                                        <option value="">-- Choose Rolling Stock --</option>
                                        <c:forEach var="w" items="${availableWagons}">
                                            <option value="${w.wagonId}">
                                                ${w.wagonNumber} - ${w.wagonType} (${w.capacityTonnes} MT) @ ${w.currentStationCode != null ? w.currentStationCode : 'Yard'}
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <div class="row g-2 mb-3">
                                    <div class="col-md-6">
                                        <label class="form-label small fw-bold text-muted">ORIGIN STATION</label>
                                        <select name="sourceStationId" class="form-select" required>
                                            <c:forEach var="stn" items="${stations}">
                                                <option value="${stn.stationId}">${stn.stationCode} - ${stn.stationName}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label small fw-bold text-muted">DESTINATION STATION</label>
                                        <select name="destinationStationId" class="form-select" required>
                                            <c:forEach var="stn" items="${stations}">
                                                <option value="${stn.stationId}">${stn.stationCode} - ${stn.stationName}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                </div>

                                <div class="mb-4">
                                    <label class="form-label small fw-bold text-muted">DISPATCH MANIFEST / REMARKS</label>
                                    <textarea name="remarks" class="form-control" rows="2" placeholder="e.g. Dispatched loaded coal freight train No. 12822."></textarea>
                                </div>

                                <button type="submit" class="btn btn-navy w-100 py-2 fw-semibold">
                                    <i class="bi bi-box-arrow-right me-1"></i>Dispatch Wagon Onto Track
                                </button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <div class="text-center py-5 text-muted">
                                <i class="bi bi-boxes display-4 text-secondary mb-3 d-block"></i>
                                <h6>No Available Wagons for Dispatch</h6>
                                <p class="small">All wagons are currently in transit or handling cargo at yards.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

</div>

<script>
    // Pre-populate arrival datetime with current local ISO timestamp
    document.addEventListener("DOMContentLoaded", function () {
        const arrivalInput = document.getElementById('arrivalDateTimeInput');
        if (arrivalInput) {
            const now = new Date();
            now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
            arrivalInput.value = now.toISOString().slice(0, 16);
        }
    });
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
