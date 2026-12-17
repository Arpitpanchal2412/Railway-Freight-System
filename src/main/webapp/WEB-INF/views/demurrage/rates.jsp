<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Demurrage Tariff Rates - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Demurrage Tariff &amp; Free-Time Configuration</h3>
            <p class="text-muted small mb-0">Define permitted free dwell hours and hourly demurrage penalty tariffs per rolling stock category</p>
        </div>
        <div>
            <button class="btn btn-navy" data-bs-toggle="modal" data-bs-target="#addRateModal">
                <i class="bi bi-plus-lg me-1"></i>Add Tariff Category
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

    <!-- Demurrage Calculation Formula Explainer Card -->
    <div class="card border-0 shadow-sm rounded-3 mb-4 bg-white">
        <div class="card-body p-4">
            <div class="row align-items-center">
                <div class="col-md-7">
                    <h5 class="fw-bold text-navy mb-2"><i class="bi bi-calculator me-2 text-primary"></i>Statutory Demurrage Calculation Rule</h5>
                    <div class="p-3 bg-light rounded-3 font-monospace small mb-2 border">
                        <strong>Chargeable Hours</strong> = MAX(0, Actual Dwell Hours - Permitted Free Hours)<br>
                        <strong>Demurrage Amount</strong> = Chargeable Hours &times; Hourly Demurrage Rate (₹)
                    </div>
                    <div class="small text-muted">
                        &bull; Time is tracked from recorded yard arrival to departure release.<br>
                        &bull; Wagons released within permitted free hours incur zero (₹0.00) charges.
                    </div>
                </div>
                <div class="col-md-5 text-center border-start py-3">
                    <span class="badge bg-navy px-3 py-2 mb-2">Rule Engine Status: ACTIVE</span>
                    <div class="text-muted small">Standard Indian Railways Rates Benchmark</div>
                </div>
            </div>
        </div>
    </div>

    <!-- Rates Table Card -->
    <div class="card border-0 shadow-sm rounded-3 bg-white">
        <div class="card-header bg-white border-bottom py-3 px-4 d-flex justify-content-between align-items-center">
            <div>
                <h5 class="fw-bold text-navy mb-0">Configured Tariff Rates (${rates.size()})</h5>
                <div class="text-muted small">Active demurrage parameters applied across all freight terminals</div>
            </div>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>WAGON CLASSIFICATION</th>
                            <th>PERMITTED FREE TIME</th>
                            <th>HOURLY DEMURRAGE RATE</th>
                            <th>EFFECTIVE DATE</th>
                            <th>STATUS</th>
                            <th>UPDATED BY</th>
                            <th class="text-end pe-4">ACTION</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="r" items="${rates}">
                            <tr>
                                <td class="fw-bold text-navy">
                                    <i class="bi bi-box-seam me-2 text-primary"></i>${r.wagonType}
                                </td>
                                <td>
                                    <span class="badge bg-light text-success border fs-6 fw-bold">
                                        <i class="bi bi-clock me-1"></i>${r.freeHours} Hours
                                    </span>
                                </td>
                                <td class="fw-bold text-navy">
                                    ₹<fmt:formatNumber value="${r.hourlyRate}" pattern="#,##0.00" /> / hr
                                </td>
                                <td class="small text-muted">${r.effectiveDate}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${r.active}">
                                            <span class="badge bg-success">ACTIVE</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary">INACTIVE</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="small text-muted">${r.updatedByName != null ? r.updatedByName : 'System Admin'}</td>
                                <td class="text-end pe-4">
                                    <button class="btn btn-outline-primary btn-sm"
                                            onclick="openEditRateModal('${r.rateId}', '${r.wagonType}', '${r.freeHours}', '${r.hourlyRate}', ${r.active})">
                                        <i class="bi bi-pencil-square me-1"></i>Configure
                                    </button>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

</div>

<!-- Modal: Add Tariff Category -->
<div class="modal fade" id="addRateModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-navy text-white">
                <h5 class="modal-title fw-bold"><i class="bi bi-plus-circle me-2"></i>Add New Tariff Category</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/demurrage-rates" method="post">
                <input type="hidden" name="action" value="add">
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">WAGON TYPE CLASSIFICATION</label>
                        <input type="text" name="wagonType" class="form-control" placeholder="e.g. Brake Van (BVZC)" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">PERMITTED FREE DWELL HOURS</label>
                        <input type="number" step="0.5" min="1" max="72" name="freeHours" class="form-control" placeholder="e.g. 8.00" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">HOURLY DEMURRAGE RATE (₹)</label>
                        <input type="number" step="1" min="10" max="5000" name="hourlyRate" class="form-control" placeholder="e.g. 150.00" required>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-navy"><i class="bi bi-save me-1"></i>Save Tariff</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal: Edit Tariff Rate -->
<div class="modal fade" id="editRateModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-navy text-white">
                <h5 class="modal-title fw-bold"><i class="bi bi-sliders me-2"></i>Adjust Demurrage Tariff</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/demurrage-rates" method="post">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="rateId" id="editRateId">
                <div class="modal-body p-4">
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">WAGON TYPE</label>
                        <input type="text" id="editWagonType" class="form-control" readonly disabled>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">PERMITTED FREE DWELL HOURS</label>
                        <input type="number" step="0.5" min="1" max="72" name="freeHours" id="editFreeHours" class="form-control" required>
                        <div class="form-text">Loading/unloading dwell allowed before charges begin.</div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-bold text-muted">HOURLY DEMURRAGE PENALTY (₹)</label>
                        <input type="number" step="1" min="10" max="5000" name="hourlyRate" id="editHourlyRate" class="form-control" required>
                        <div class="form-text">Applied to each chargeable hour exceeding free time.</div>
                    </div>
                    <div class="form-check form-switch mt-3">
                        <input class="form-check-input" type="checkbox" name="isActive" id="editIsActive">
                        <label class="form-check-label fw-semibold" for="editIsActive">Tariff Rule Active</label>
                    </div>
                </div>
                <div class="modal-footer bg-light">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg me-1"></i>Update Tariff</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    function openEditRateModal(id, type, freeHours, hourlyRate, active) {
        document.getElementById('editRateId').value = id;
        document.getElementById('editWagonType').value = type;
        document.getElementById('editFreeHours').value = freeHours;
        document.getElementById('editHourlyRate').value = hourlyRate;
        document.getElementById('editIsActive').checked = (active === true || active === 'true');
        new bootstrap.Modal(document.getElementById('editRateModal')).show();
    }
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
