<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Generate Tax Invoice - Railway Freight Demurrage" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Generate Freight Demurrage Invoice</h3>
            <p class="text-muted small mb-0">Create an official GST-compliant tax invoice for assessed demurrage charges</p>
        </div>
        <div>
            <a href="${pageContext.request.contextPath}/invoices" class="btn btn-outline-secondary">
                <i class="bi bi-arrow-left me-1"></i>Back to Invoices
            </a>
        </div>
    </div>

    <!-- Alerts -->
    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger alert-dismissible fade show shadow-sm" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>${sessionScope.flashError}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashError" scope="session" />
    </c:if>

    <div class="row g-4">
        <!-- Main Form Column -->
        <div class="col-12 col-lg-7">
            <div class="card border-0 shadow-sm rounded-3 bg-white p-4">
                <h5 class="fw-bold text-navy mb-3">Invoice Details</h5>

                <form action="${pageContext.request.contextPath}/invoices" method="POST" id="invoiceForm">
                    <input type="hidden" name="action" value="generate">

                    <!-- Select Demurrage Charge -->
                    <div class="mb-3">
                        <label class="form-label fw-semibold text-secondary small">SELECT DEMURRAGE CHARGE <span class="text-danger">*</span></label>
                        <select class="form-select" name="chargeId" id="chargeSelect" required onchange="onChargeChange(this)">
                            <option value="">-- Choose Assessed Demurrage Charge --</option>
                            <c:forEach var="chg" items="${uninvoicedCharges}">
                                <option value="${chg.chargeId}" 
                                        data-wagon="${chg.wagonNumber}"
                                        data-stn="${chg.stationCode}"
                                        data-arrival="<fmt:formatDate value='${chg.arrivalTime}' pattern='dd-MMM-yyyy HH:mm'/>"
                                        data-departure="<fmt:formatDate value='${chg.departureTime}' pattern='dd-MMM-yyyy HH:mm'/>"
                                        data-actual="${chg.actualHours}"
                                        data-free="${chg.permittedFreeHours}"
                                        data-excess="${chg.chargeableHours}"
                                        data-rate="${chg.hourlyRate}"
                                        data-amount="${chg.demurrageAmount}"
                                        ${(selectedCharge != null && selectedCharge.chargeId == chg.chargeId) ? 'selected' : ''}>
                                    Charge #${chg.chargeId} - Wagon ${chg.wagonNumber} @ ${chg.stationCode} (₹${chg.demurrageAmount})
                                </option>
                            </c:forEach>
                        </select>
                        <div class="form-text">Only completed movements with assessed demurrage that have not yet been billed are listed.</div>
                    </div>

                    <!-- Customer / Consignee Details -->
                    <div class="mb-3">
                        <label class="form-label fw-semibold text-secondary small">CUSTOMER / CONSIGNEE NAME <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="customerName" id="customerName" placeholder="e.g. Adani Logistics Ltd / Tata Steel Freight Siding" required>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-7">
                            <label class="form-label fw-semibold text-secondary small">CUSTOMER GSTIN (TAX ID)</label>
                            <input type="text" class="form-control text-uppercase" name="customerGst" id="customerGst" placeholder="e.g. 07AAAAA1234A1Z5" maxlength="15">
                        </div>
                        <div class="col-md-5">
                            <label class="form-label fw-semibold text-secondary small">GST TAX RATE (%)</label>
                            <div class="input-group">
                                <input type="number" step="0.01" class="form-control" name="taxRate" id="taxRate" value="18.00" required onchange="calculateAmounts()">
                                <span class="input-group-text">%</span>
                            </div>
                        </div>
                    </div>

                    <div class="d-grid mt-4">
                        <button type="submit" class="btn btn-navy btn-lg shadow-sm">
                            <i class="bi bi-file-earmark-check me-2"></i>Generate Official Tax Invoice
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Demurrage Breakdown Preview Column -->
        <div class="col-12 col-lg-5">
            <div class="card border-0 shadow-sm rounded-3 bg-white p-4">
                <h5 class="fw-bold text-navy mb-3">Live Charge Breakdown</h5>

                <div id="noChargeSelected" class="text-center py-4 text-muted">
                    <i class="bi bi-info-circle display-5 text-secondary opacity-50 d-block mb-2"></i>
                    <p class="small">Please select a demurrage charge from the left dropdown to preview the dwell metrics and total billing amounts.</p>
                </div>

                <div id="chargePreview" style="display: none;">
                    <div class="p-3 bg-light rounded-3 mb-3 border">
                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted small">Wagon Number:</span>
                            <span class="fw-bold text-navy font-monospace" id="prevWagon">-</span>
                        </div>
                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted small">Station / Yard:</span>
                            <span class="fw-semibold text-dark" id="prevStn">-</span>
                        </div>
                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted small">Arrival:</span>
                            <span class="text-dark small" id="prevArrival">-</span>
                        </div>
                        <div class="d-flex justify-content-between">
                            <span class="text-muted small">Departure:</span>
                            <span class="text-dark small" id="prevDeparture">-</span>
                        </div>
                    </div>

                    <ul class="list-group list-group-flush mb-3">
                        <li class="list-group-item d-flex justify-content-between px-0">
                            <span class="text-muted small">Actual Occupancy:</span>
                            <span class="fw-semibold" id="prevActual">0.00 hrs</span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0">
                            <span class="text-muted small">Permitted Free Time:</span>
                            <span class="fw-semibold text-success" id="prevFree">0.00 hrs</span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0">
                            <span class="text-muted small">Chargeable Excess:</span>
                            <span class="fw-bold text-danger" id="prevExcess">0.00 hrs</span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0">
                            <span class="text-muted small">Hourly Tariff:</span>
                            <span class="fw-semibold" id="prevRate">₹0.00 / hr</span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0">
                            <span class="text-muted small">Base Demurrage:</span>
                            <span class="fw-bold" id="prevBase">₹0.00</span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0">
                            <span class="text-muted small">GST (<span id="prevTaxPct">18</span>%):</span>
                            <span class="fw-semibold text-secondary" id="prevTax">₹0.00</span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between px-0 pt-3 border-top">
                            <span class="fw-bold text-navy fs-6">Total Payable:</span>
                            <span class="fw-bold text-navy fs-5" id="prevTotal">₹0.00</span>
                        </li>
                    </ul>

                    <div class="alert alert-info py-2 px-3 small mb-0">
                        <i class="bi bi-shield-check me-1"></i>Official Invoice will generate a unique sequence reference and enable instant PDF printing.
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
let currentBaseAmount = 0.0;

function onChargeChange(select) {
    const selected = select.options[select.selectedIndex];
    if (!selected || !selected.value) {
        document.getElementById("noChargeSelected").style.display = "block";
        document.getElementById("chargePreview").style.display = "none";
        currentBaseAmount = 0;
        return;
    }

    document.getElementById("noChargeSelected").style.display = "none";
    document.getElementById("chargePreview").style.display = "block";

    document.getElementById("prevWagon").textContent = selected.getAttribute("data-wagon");
    document.getElementById("prevStn").textContent = selected.getAttribute("data-stn");
    document.getElementById("prevArrival").textContent = selected.getAttribute("data-arrival");
    document.getElementById("prevDeparture").textContent = selected.getAttribute("data-departure");
    document.getElementById("prevActual").textContent = parseFloat(selected.getAttribute("data-actual")).toFixed(2) + " hrs";
    document.getElementById("prevFree").textContent = parseFloat(selected.getAttribute("data-free")).toFixed(2) + " hrs";
    document.getElementById("prevExcess").textContent = parseFloat(selected.getAttribute("data-excess")).toFixed(2) + " hrs";
    document.getElementById("prevRate").textContent = "₹" + parseFloat(selected.getAttribute("data-rate")).toFixed(2) + " / hr";

    currentBaseAmount = parseFloat(selected.getAttribute("data-amount")) || 0;
    calculateAmounts();
}

function calculateAmounts() {
    const taxRateInput = document.getElementById("taxRate");
    const taxRate = parseFloat(taxRateInput.value) || 0;
    const taxAmount = (currentBaseAmount * taxRate) / 100;
    const totalAmount = currentBaseAmount + taxAmount;

    document.getElementById("prevBase").textContent = "₹" + currentBaseAmount.toFixed(2);
    document.getElementById("prevTaxPct").textContent = taxRate.toFixed(2);
    document.getElementById("prevTax").textContent = "₹" + taxAmount.toFixed(2);
    document.getElementById("prevTotal").textContent = "₹" + totalAmount.toFixed(2);
}

document.addEventListener("DOMContentLoaded", function() {
    const select = document.getElementById("chargeSelect");
    if (select && select.value) {
        onChargeChange(select);
    }
});
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
