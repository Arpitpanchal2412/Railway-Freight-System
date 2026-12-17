<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="pageTitle" value="Invoice #${invoice.invoiceNumber} - Railway Freight Demurrage" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="container-fluid px-0">

    <!-- Page Header & Action Bar -->
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 d-print-none">
        <div>
            <div class="d-flex align-items-center gap-2">
                <a href="${pageContext.request.contextPath}/invoices" class="btn btn-sm btn-outline-secondary">
                    <i class="bi bi-arrow-left"></i>
                </a>
                <h3 class="fw-bold text-navy mb-0">Invoice: ${invoice.invoiceNumber}</h3>
                <c:choose>
                    <c:when test="${invoice.paymentStatus == 'PAID'}">
                        <span class="badge bg-success-subtle text-success border border-success px-2 py-1">PAID</span>
                    </c:when>
                    <c:when test="${invoice.paymentStatus == 'PENDING'}">
                        <span class="badge bg-warning-subtle text-warning-emphasis border border-warning px-2 py-1">PENDING</span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge bg-danger-subtle text-danger border border-danger px-2 py-1">${invoice.paymentStatus}</span>
                    </c:otherwise>
                </c:choose>
            </div>
            <p class="text-muted small mb-0 mt-1">Official Freight Operations Demurrage Settlement Document</p>
        </div>

        <div class="d-flex gap-2">
            <button onclick="window.print()" class="btn btn-outline-secondary">
                <i class="bi bi-printer me-1"></i>Print
            </button>
            <a href="${pageContext.request.contextPath}/invoices?action=pdf&id=${invoice.invoiceId}" target="_blank" class="btn btn-primary">
                <i class="bi bi-file-earmark-pdf me-1"></i>Download PDF
            </a>
            <c:if test="${invoice.paymentStatus != 'PAID'}">
                <button class="btn btn-success" data-bs-toggle="modal" data-bs-target="#recordPaymentModal">
                    <i class="bi bi-credit-card me-1"></i>Record Payment
                </button>
            </c:if>
        </div>
    </div>

    <!-- Alert Notifications -->
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success alert-dismissible fade show shadow-sm d-print-none" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i>${sessionScope.flashSuccess}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashSuccess" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger alert-dismissible fade show shadow-sm d-print-none" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>${sessionScope.flashError}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashError" scope="session" />
    </c:if>

    <!-- Printable Invoice Document Card -->
    <div class="card border-0 shadow-sm rounded-3 bg-white p-4 p-md-5 mb-4" id="printableInvoice">
        <!-- Invoice Header -->
        <div class="row align-items-center pb-4 border-bottom mb-4">
            <div class="col-sm-7">
                <div class="d-flex align-items-center gap-3">
                    <i class="bi bi-train-front-fill fs-1 text-navy"></i>
                    <div>
                        <h4 class="fw-bold text-navy mb-0">INDIAN RAILWAYS FREIGHT OPERATIONS</h4>
                        <div class="text-secondary small">Ministry of Railways &bull; Freight Operations Information System (FOIS)</div>
                    </div>
                </div>
            </div>
            <div class="col-sm-5 text-sm-end mt-3 mt-sm-0">
                <h5 class="fw-bold text-navy mb-0">TAX INVOICE</h5>
                <div class="text-muted small">Invoice No: <span class="fw-bold text-dark">${invoice.invoiceNumber}</span></div>
                <div class="text-muted small">Date: <fmt:formatDate value="${invoice.invoiceDate}" pattern="dd-MMM-yyyy HH:mm"/></div>
            </div>
        </div>

        <!-- Customer & Billing Entity Info -->
        <div class="row mb-4">
            <div class="col-sm-6 mb-3 mb-sm-0">
                <div class="text-secondary small fw-bold text-uppercase mb-1">Billed To (Consignee):</div>
                <h6 class="fw-bold text-navy mb-1">${invoice.customerName}</h6>
                <c:if test="${not empty invoice.customerGst}">
                    <div class="text-muted small">GSTIN: <span class="fw-semibold text-dark">${invoice.customerGst}</span></div>
                </c:if>
                <div class="text-muted small">Demurrage Reference: Charge #${invoice.chargeId}</div>
            </div>
            <div class="col-sm-6 text-sm-end">
                <div class="text-secondary small fw-bold text-uppercase mb-1">Station &amp; Terminal Details:</div>
                <h6 class="fw-bold text-dark mb-1">${invoice.stationName} (${invoice.stationCode})</h6>
                <div class="text-muted small">Wagon Number: <span class="fw-bold text-navy font-monospace">${invoice.wagonNumber}</span></div>
                <div class="text-muted small">Wagon Type: ${invoice.wagonType}</div>
            </div>
        </div>

        <!-- Demurrage Dwell Breakdown Table -->
        <div class="table-responsive mb-4">
            <table class="table table-bordered align-middle">
                <thead class="table-light">
                    <tr>
                        <th>Wagon &amp; Terminal</th>
                        <th>Arrival Time</th>
                        <th>Departure Time</th>
                        <th class="text-center">Actual Dwell</th>
                        <th class="text-center">Free Time</th>
                        <th class="text-center">Chargeable Excess</th>
                        <th class="text-end">Hourly Rate</th>
                        <th class="text-end">Amount</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>
                            <div class="fw-bold font-monospace">${invoice.wagonNumber}</div>
                            <div class="small text-muted">${invoice.wagonType}</div>
                            <div class="small text-secondary">${invoice.stationCode}</div>
                        </td>
                        <td class="small">
                            <fmt:formatDate value="${invoice.arrivalTime}" pattern="dd-MMM-yyyy HH:mm"/>
                        </td>
                        <td class="small">
                            <fmt:formatDate value="${invoice.departureTime}" pattern="dd-MMM-yyyy HH:mm"/>
                        </td>
                        <td class="text-center fw-semibold">${invoice.actualHours} hrs</td>
                        <td class="text-center text-success">${invoice.permittedFreeHours} hrs</td>
                        <td class="text-center fw-bold text-danger">${invoice.chargeableHours} hrs</td>
                        <td class="text-end">₹<fmt:formatNumber value="${invoice.hourlyRate}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td class="text-end fw-bold">₹<fmt:formatNumber value="${invoice.demurrageAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                    </tr>
                </tbody>
            </table>
        </div>

        <!-- Totals Calculation Summary -->
        <div class="row justify-content-end mb-4">
            <div class="col-sm-6 col-md-5">
                <div class="border rounded-3 p-3 bg-light">
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted small">Demurrage Base Amount:</span>
                        <span class="fw-bold text-dark">₹<fmt:formatNumber value="${invoice.demurrageAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted small">CGST (9.00%):</span>
                        <span class="text-secondary">₹<fmt:formatNumber value="${invoice.taxAmount / 2}" type="number" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted small">SGST (9.00%):</span>
                        <span class="text-secondary">₹<fmt:formatNumber value="${invoice.taxAmount / 2}" type="number" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                    <div class="d-flex justify-content-between pt-2 border-top">
                        <span class="fw-bold text-navy fs-6">Grand Total Payable:</span>
                        <span class="fw-bold text-navy fs-5">₹<fmt:formatNumber value="${invoice.totalAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                </div>
            </div>
        </div>

        <!-- Terms and Notes -->
        <div class="pt-3 border-top text-muted small">
            <strong>Notes:</strong>
            <ul class="mb-0 ps-3">
                <li>Demurrage charges are levied in accordance with the Indian Railways Commercial Freight Tariff rules.</li>
                <li>Free allowance hours are calculated from actual placement at station siding until departure timestamp.</li>
                <li>This is a computer-generated tax invoice generated by the Railway Freight Operations System.</li>
            </ul>
        </div>
    </div>

    <!-- Payments Ledger Card -->
    <div class="card border-0 shadow-sm rounded-3 bg-white p-4 d-print-none">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h5 class="fw-bold text-navy mb-0">Settlement &amp; Remittance History</h5>
            <c:if test="${invoice.paymentStatus != 'PAID'}">
                <button class="btn btn-sm btn-outline-success" data-bs-toggle="modal" data-bs-target="#recordPaymentModal">
                    <i class="bi bi-plus-circle me-1"></i>Record Remittance
                </button>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${not empty payments}">
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>PAYMENT ID</th>
                                <th>DATE &amp; TIME</th>
                                <th>MODE</th>
                                <th>TRANSACTION REF</th>
                                <th>AMOUNT PAID</th>
                                <th>STATUS</th>
                                <th>RECORDED BY</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="pay" items="${payments}">
                                <tr>
                                    <td>#${pay.paymentId}</td>
                                    <td><fmt:formatDate value="${pay.paymentDate}" pattern="dd-MMM-yyyy HH:mm"/></td>
                                    <td><span class="badge bg-light text-dark border">${pay.paymentMode}</span></td>
                                    <td class="font-monospace fw-semibold">${pay.transactionReference}</td>
                                    <td class="fw-bold text-success">₹<fmt:formatNumber value="${pay.amountPaid}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                    <td>
                                        <span class="badge bg-success-subtle text-success border border-success">${pay.status}</span>
                                    </td>
                                    <td class="small text-muted">${pay.recordedByName != null ? pay.recordedByName : 'System'}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="text-center py-4 text-muted">
                    <i class="bi bi-credit-card-2-front display-6 text-secondary opacity-50 d-block mb-2"></i>
                    <p class="small mb-0">No payment records logged yet for this invoice. Payment status is currently <strong>${invoice.paymentStatus}</strong>.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<!-- Record Payment Modal -->
<div class="modal fade" id="recordPaymentModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold text-navy">Record Payment Remittance</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <form action="${pageContext.request.contextPath}/payments" method="POST">
                <input type="hidden" name="invoiceId" value="${invoice.invoiceId}">
                <input type="hidden" name="redirect" value="invoice">

                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">INVOICE NUMBER</label>
                        <input type="text" class="form-control" value="${invoice.invoiceNumber}" readonly>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">TOTAL PAYABLE AMOUNT</label>
                        <div class="input-group">
                            <span class="input-group-text">₹</span>
                            <input type="text" class="form-control" value="<fmt:formatNumber value='${invoice.totalAmount}' type='number' minFractionDigits='2' maxFractionDigits='2'/>" readonly>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">AMOUNT TO PAY (₹) <span class="text-danger">*</span></label>
                        <div class="input-group">
                            <span class="input-group-text">₹</span>
                            <input type="number" step="0.01" class="form-control" name="amountPaid" value="${invoice.totalAmount}" required>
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
                        <input type="text" class="form-control font-monospace" name="transactionRef" placeholder="e.g. UTR2026110900123" required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label text-secondary small fw-semibold">REMARKS / BANK DETAILS</label>
                        <input type="text" class="form-control" name="remarks" placeholder="e.g. Remitted from State Bank of India A/C">
                    </div>
                </div>

                <div class="modal-footer">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-navy">
                        <i class="bi bi-check2-circle me-1"></i>Confirm &amp; Record Payment
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
