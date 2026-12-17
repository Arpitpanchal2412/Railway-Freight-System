<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Payment Collections - Railway Freight Demurrage" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <h3 class="fw-bold text-navy mb-1">Freight Demurrage Payment Collections</h3>
            <p class="text-muted small mb-0">Record remittances, track transaction references, and manage payment settlements</p>
        </div>
        <div>
            <button class="btn btn-navy" data-bs-toggle="modal" data-bs-target="#recordPaymentModal">
                <i class="bi bi-plus-lg me-1"></i>Record New Remittance
            </button>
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

    <!-- KPI Summary Row -->
    <div class="row g-3 mb-4">
        <div class="col-12 col-sm-6 col-xl-4">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Total Collections</div>
                        <h3 class="fw-bold text-success mt-1 mb-0">₹<fmt:formatNumber value="${totalPaid != null ? totalPaid : 0}" type="number" minFractionDigits="2" maxFractionDigits="2"/></h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-success">
                        <i class="bi bi-cash-coin fs-3"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-4">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Total Remittances Recorded</div>
                        <h3 class="fw-bold text-navy mt-1 mb-0">${payments.size()}</h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-primary">
                        <i class="bi bi-receipt fs-3"></i>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-4">
            <div class="card stat-card p-3">
                <div class="d-flex align-items-center justify-content-between">
                    <div>
                        <div class="text-muted small fw-semibold text-uppercase">Pending Invoices Awaiting Settlement</div>
                        <h3 class="fw-bold text-warning mt-1 mb-0">${pendingCount != null ? pendingCount : 0}</h3>
                    </div>
                    <div class="rounded-circle p-3 bg-light text-warning">
                        <i class="bi bi-hourglass-split fs-3"></i>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Payments Ledger Table -->
    <div class="card border-0 shadow-sm rounded-3 bg-white">
        <div class="card-header bg-white border-bottom py-3 px-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
                <h5 class="fw-bold text-navy mb-0">Payment Ledger</h5>
                <div class="text-muted small">All processed electronic and cash demurrage settlements</div>
            </div>
            <div style="min-width: 280px;">
                <div class="input-group input-group-sm">
                    <span class="input-group-text bg-light border-end-0"><i class="bi bi-search"></i></span>
                    <input type="text" class="form-control border-start-0" id="paymentSearchInput" placeholder="Search reference, invoice #, mode...">
                </div>
            </div>
        </div>

        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" id="paymentsTable">
                    <thead class="table-light">
                        <tr>
                            <th style="width: 100px;">RECEIPT ID</th>
                            <th>DATE &amp; TIME</th>
                            <th>INVOICE #</th>
                            <th>TRANSACTION REF</th>
                            <th>PAYMENT MODE</th>
                            <th>AMOUNT PAID</th>
                            <th>STATUS</th>
                            <th>REMARKS / BANK</th>
                            <th style="width: 130px;">RECORDED BY</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty payments}">
                                <c:forEach var="pay" items="${payments}">
                                    <tr>
                                        <td class="fw-bold text-secondary">#${pay.paymentId}</td>
                                        <td class="small">
                                            <fmt:formatDate value="${pay.paymentDate}" pattern="dd-MMM-yyyy HH:mm"/>
                                        </td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/invoices?action=view&id=${pay.invoiceId}" class="fw-bold text-navy text-decoration-none">
                                                ${pay.invoiceNumber}
                                            </a>
                                        </td>
                                        <td class="font-monospace fw-semibold text-dark">${pay.transactionReference}</td>
                                        <td>
                                            <span class="badge bg-light text-dark border">${pay.paymentMode}</span>
                                        </td>
                                        <td class="fw-bold text-success">₹<fmt:formatNumber value="${pay.amountPaid}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                        <td>
                                            <span class="badge bg-success-subtle text-success border border-success">
                                                <i class="bi bi-check-circle-fill me-1"></i>${pay.status}
                                            </span>
                                        </td>
                                        <td class="small text-muted">${not empty pay.remarks ? pay.remarks : '-'}</td>
                                        <td class="small text-muted">${not empty pay.recordedByName ? pay.recordedByName : 'Operator'}</td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="9" class="text-center py-5 text-muted">
                                        <i class="bi bi-cash-stack display-4 d-block mb-3 text-secondary opacity-50"></i>
                                        <h6>No payment records found</h6>
                                        <p class="small text-muted mb-0">Record settlements against generated freight invoices.</p>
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

<!-- Modal: Record New Remittance -->
<div class="modal fade" id="recordPaymentModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold text-navy">Record Payment Remittance</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/payments" method="POST">
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">SELECT PENDING INVOICE <span class="text-danger">*</span></label>
                        <select class="form-select" name="invoiceId" id="modalInvoiceSelect" required onchange="onModalInvoiceChange(this)">
                            <option value="">-- Choose Pending Invoice --</option>
                            <c:forEach var="inv" items="${pendingInvoices}">
                                <option value="${inv.invoiceId}" data-amount="${inv.totalAmount}">
                                    ${inv.invoiceNumber} - ${inv.customerName} (Due: ₹<fmt:formatNumber value="${inv.totalAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/>)
                                </option>
                            </c:forEach>
                        </select>
                        <c:if test="${empty pendingInvoices}">
                            <div class="form-text text-success"><i class="bi bi-check-circle"></i> No pending invoices outstanding! All invoices are settled.</div>
                        </c:if>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">AMOUNT PAID (₹) <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <span class="input-group-text">₹</span>
                            <input type="number" step="0.01" class="form-control" name="amountPaid" id="modalAmountPaid" placeholder="0.00" required>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">PAYMENT MODE <span class="text-danger">*</span></label>
                        <select class="form-select" name="paymentMode" required>
                            <option value="NET_BANKING">Net Banking / Corporate Portal</option>
                            <option value="NEFT_RTGS" selected>NEFT / RTGS Wire Transfer</option>
                            <option value="UPI">UPI Digital Payment</option>
                            <option value="CHEQUE">Banker's Cheque / Demand Draft</option>
                            <option value="CASH">Station Cash Counter</option>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">TRANSACTION REFERENCE / UTR <span class="text-danger">*</span></label>
                        <input type="text" class="form-control font-monospace" name="transactionRef" placeholder="e.g. UTR20261111998822" required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">REMARKS / BANK REFERENCE</label>
                        <input type="text" class="form-control" name="remarks" placeholder="e.g. Cleared via PNB Freight Collection account">
                    </div>
                </div>

                <div class="modal-footer">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-navy" ${empty pendingInvoices ? 'disabled' : ''}>
                        <i class="bi bi-check2-circle me-1"></i>Confirm &amp; Record Payment
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
function onModalInvoiceChange(select) {
    const opt = select.options[select.selectedIndex];
    if (opt && opt.getAttribute("data-amount")) {
        document.getElementById("modalAmountPaid").value = opt.getAttribute("data-amount");
    }
}

document.addEventListener("DOMContentLoaded", function () {
    const searchInput = document.getElementById("paymentSearchInput");
    const table = document.getElementById("paymentsTable");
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
