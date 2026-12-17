package com.railway.controller;

import com.railway.model.Invoice;
import com.railway.model.Payment;
import com.railway.model.User;
import com.railway.service.BillingService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Controller managing railway freight demurrage payment collections,
 * payment history ledger, and remittance receipts.
 */
@WebServlet("/payments")
public class PaymentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(PaymentServlet.class);

    private BillingService billingService;

    @Override
    public void init() throws ServletException {
        this.billingService = new BillingService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<Payment> paymentList = billingService.getAllPayments();
        List<Invoice> pendingInvoices = billingService.getInvoicesByStatus("PENDING");

        request.setAttribute("payments", paymentList);
        request.setAttribute("pendingInvoices", pendingInvoices);
        request.setAttribute("totalPaid", billingService.getTotalPaidAmount());
        request.setAttribute("pendingCount", billingService.getPendingInvoiceCount());
        request.setAttribute("activeMenu", "payments");

        request.getRequestDispatcher("/WEB-INF/views/billing/payments.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");
        int userId = (currentUser != null) ? currentUser.getUserId() : 1;

        String redirectTarget = request.getParameter("redirect");

        try {
            String invoiceIdParam = request.getParameter("invoiceId");
            if (invoiceIdParam == null || invoiceIdParam.trim().isEmpty()) {
                throw new IllegalArgumentException("Invoice selection is mandatory.");
            }
            int invoiceId = Integer.parseInt(invoiceIdParam.trim());

            String amountParam = request.getParameter("amountPaid");
            if (amountParam == null || amountParam.trim().isEmpty()) {
                throw new IllegalArgumentException("Amount paid is required.");
            }
            BigDecimal amountPaid = new BigDecimal(amountParam.trim());

            String paymentMode = request.getParameter("paymentMode");
            String transactionRef = request.getParameter("transactionRef");
            String remarks = request.getParameter("remarks");

            Payment payment = billingService.recordPayment(invoiceId, amountPaid, paymentMode, 
                    transactionRef, userId, remarks);

            session.setAttribute("flashSuccess", "Payment receipt #" + payment.getPaymentId() + 
                    " of ₹" + payment.getAmountPaid() + " registered successfully! (Ref: " + payment.getTransactionReference() + ")");

            if ("invoice".equalsIgnoreCase(redirectTarget)) {
                response.sendRedirect(request.getContextPath() + "/invoices?action=view&id=" + invoiceId);
            } else {
                response.sendRedirect(request.getContextPath() + "/payments");
            }
        } catch (Exception e) {
            logger.error("Error recording payment: {}", e.getMessage(), e);
            session.setAttribute("flashError", "Failed to record payment: " + e.getMessage());

            if ("invoice".equalsIgnoreCase(redirectTarget) && request.getParameter("invoiceId") != null) {
                response.sendRedirect(request.getContextPath() + "/invoices?action=view&id=" + request.getParameter("invoiceId"));
            } else {
                response.sendRedirect(request.getContextPath() + "/payments");
            }
        }
    }
}
