<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Demurrage Invoices - Railway Freight Logistics" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Demurrage Invoices</h3>
            <p class="text-muted small mb-0">Generate, track, and download official freight demurrage tax invoices</p>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/invoices?action=create" class="btn btn-navy">
                <i class="bi bi-file-earmark-plus me-1"></i>Generate New Invoice
            </a>
        </div>
    </div>

    <!-- Alert Notifications -->
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i>${sessionScope.flashSuccess}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashSuccess" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger alert-dismissible fade show shadow-sm" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>${sessionScope.flashError}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashError" scope="session" />
    </c:if>

    <!-- Top KPI Cards -->
    <div class="row g-3 mb-4">
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Total Invoices</div>
                        <h3 class="fw-bold text-navy mt-1 mb-0">${invoices.size()}</h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-primary">
                        <i class="bi bi-receipt-cutoff fs-3"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Pending Invoices</div>
                        <h3 class="fw-bold text-warning mt-1 mb-0">${pendingCount != null ? pendingCount : 0}</h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-warning">
                        <i class="bi bi-hourglass-split fs-3"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Total Realized (Paid)</div>
                        <h3 class="fw-bold text-success mt-1 mb-0">₹<fmt:formatNumber value="${totalPaid != null ? totalPaid : 0}" type="number" minFractionDigits="2" maxFractionDigits="2"/></h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-success">
                        <i class="bi bi-check2-circle fs-3"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Outstanding Receivables</div>
                        <h3 class="fw-bold text-danger mt-1 mb-0">₹<fmt:formatNumber value="${totalPending != null ? totalPending : 0}" type="number" minFractionDigits="2" maxFractionDigits="2"/></h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-danger">
                        <i class="bi bi-exclamation-circle fs-3"></i>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Filter Pills & Search -->
    <div class="card border-0 shadow-sm rounded-3 bg-white mb-4">
        <div class="card-header bg-white border-bottom py-3 px-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div class="btn-group" role="group">
                <a href="${pageContext.request.contextPath}/invoices" class="btn btn-sm ${empty param.status ? 'btn-navy' : 'btn-outline-secondary'}">
                    All Invoices
                </a>
                <a href="${pageContext.request.contextPath}/invoices?status=PENDING" class="btn btn-sm ${param.status == 'PENDING' ? 'btn-navy' : 'btn-outline-secondary'}">
                    Pending
                </a>
                <a href="${pageContext.request.contextPath}/invoices?status=PAID" class="btn btn-sm ${param.status == 'PAID' ? 'btn-navy' : 'btn-outline-secondary'}">
                    Paid
                </a>
            </div>

            <div style="min-width: 280px;">
                <div class="input-group input-group-sm">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-search"></i></span>
                    <input type="text" class="form-control border-start-0" id="invoiceSearchInput" placeholder="Search invoice #, customer, wagon...">
                </div>
            </div>
        </div>

        <!-- Invoices Table -->
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" id="invoicesTable">
                    <thead class="table-light">
                        <tr>
                            <th style="width: 140px;">INVOICE #</th>
                            <th>DATE</th>
                            <th>CUSTOMER / CONSIGNEE</th>
                            <th>WAGON / STATION</th>
                            <th>DEMURRAGE</th>
                            <th>GST (18%)</th>
                            <th>TOTAL AMOUNT</th>
                            <th>STATUS</th>
                            <th class="text-end pe-4" style="width: 160px;">ACTIONS</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty invoices}">
                                <c:forEach var="inv" items="${invoices}">
                                    <tr>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/invoices?action=view&id=${inv.invoiceId}" class="fw-bold text-decoration-none text-navy">
                                                ${inv.invoiceNumber}
                                            </a>
                                        </td>
                                        <td>
                                            <span class="text-secondary small">
                                                <fmt:formatDate value="${inv.invoiceDate}" pattern="dd-MMM-yyyy HH:mm"/>
                                            </span>
                                        </td>
                                        <td>
                                            <div class="fw-semibold text-dark">${inv.customerName}</div>
                                            <c:if test="${not empty inv.customerGst}">
                                                <div class="text-muted small" style="font-size: 0.75rem;">GSTIN: ${inv.customerGst}</div>
                                            </c:if>
                                        </td>
                                        <td>
                                            <span class="badge bg-light text-dark border font-monospace me-1">${inv.wagonNumber}</span>
                                            <span class="badge bg-light text-secondary">${inv.stationCode}</span>
                                        </td>
                                        <td>₹<fmt:formatNumber value="${inv.demurrageAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                        <td class="text-muted">₹<fmt:formatNumber value="${inv.taxAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                        <td>
                                            <span class="fw-bold text-navy">₹<fmt:formatNumber value="${inv.totalAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${inv.paymentStatus == 'PAID'}">
                                                    <span class="badge bg-success-subtle text-success border border-success px-2 py-1">
                                                        <i class="bi bi-check-circle-fill me-1"></i>PAID
                                                    </span>
                                                </c:when>
                                                <c:when test="${inv.paymentStatus == 'PENDING'}">
                                                    <span class="badge bg-warning-subtle text-warning-emphasis border border-warning px-2 py-1">
                                                        <i class="bi bi-clock-history me-1"></i>PENDING
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-danger-subtle text-danger border border-danger px-2 py-1">
                                                        ${inv.paymentStatus}
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end pe-4">
                                            <div class="btn-group btn-group-sm">
                                                <a href="${pageContext.request.contextPath}/invoices?action=view&id=${inv.invoiceId}" class="btn btn-outline-secondary" title="View Invoice">
                                                    <i class="bi bi-eye"></i>
                                                </a>
                                                <a href="${pageContext.request.contextPath}/invoices?action=pdf&id=${inv.invoiceId}" target="_blank" class="btn btn-outline-primary" title="Download PDF Invoice">
                                                    <i class="bi bi-file-earmark-pdf"></i>
                                                </a>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="9" class="text-center py-5 text-muted">
                                        <i class="bi bi-receipt display-4 d-block mb-3 text-secondary opacity-50"></i>
                                        <h6>No invoices found matching criteria</h6>
                                        <p class="small text-muted mb-0">Demurrage charges can be billed after wagon departures are registered.</p>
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

<script>
document.addEventListener("DOMContentLoaded", function () {
    const searchInput = document.getElementById("invoiceSearchInput");
    const table = document.getElementById("invoicesTable");
    if (searchInput && table) {
        searchInput.addEventListener("keyup", function () {
            const query = this.value.toLowerCase();
            const rows = table.querySelectorAll("tbody tr");
            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(query) ? "" : "none";
            });
        });
    }
});
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
