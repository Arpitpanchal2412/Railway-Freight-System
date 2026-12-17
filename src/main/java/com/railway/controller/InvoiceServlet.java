package com.railway.controller;

import com.railway.dao.DemurrageChargeDAO;
import com.railway.model.DemurrageCharge;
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
 * Controller handling invoice generation, invoice listing, detailed invoice view,
 * and streaming downloadable PDF tax invoices.
 */
@WebServlet("/invoices")
public class InvoiceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(InvoiceServlet.class);

    private BillingService billingService;
    private DemurrageChargeDAO demurrageChargeDAO;

    @Override
    public void init() throws ServletException {
        this.billingService = new BillingService();
        this.demurrageChargeDAO = new DemurrageChargeDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action.toLowerCase()) {
            case "create":
                showCreateInvoiceForm(request, response);
                break;
            case "view":
                showInvoiceDetails(request, response);
                break;
            case "download":
            case "pdf":
                downloadPdfInvoice(request, response);
                break;
            case "list":
            default:
                listInvoices(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");
        int userId = (currentUser != null) ? currentUser.getUserId() : 1;

        String action = request.getParameter("action");
        if ("generate".equalsIgnoreCase(action) || action == null) {
            try {
                String chargeIdParam = request.getParameter("chargeId");
                if (chargeIdParam == null || chargeIdParam.trim().isEmpty()) {
                    throw new IllegalArgumentException("Demurrage Charge selection is required.");
                }
                int chargeId = Integer.parseInt(chargeIdParam.trim());
                String customerName = request.getParameter("customerName");
                String customerGst = request.getParameter("customerGst");
                String taxRateParam = request.getParameter("taxRate");

                BigDecimal taxRate = new BigDecimal("18.00");
                if (taxRateParam != null && !taxRateParam.trim().isEmpty()) {
                    taxRate = new BigDecimal(taxRateParam.trim());
                }

                Invoice created = billingService.generateInvoice(chargeId, customerName, customerGst, taxRate, userId);
                session.setAttribute("flashSuccess", "Tax Invoice #" + created.getInvoiceNumber() + 
                        " generated successfully for Demurrage Charge #" + chargeId + "!");
                response.sendRedirect(request.getContextPath() + "/invoices?action=view&id=" + created.getInvoiceId());
                return;
            } catch (Exception e) {
                logger.error("Error generating invoice: {}", e.getMessage(), e);
                session.setAttribute("flashError", "Failed to generate invoice: " + e.getMessage());
                String chargeIdParam = request.getParameter("chargeId");
                response.sendRedirect(request.getContextPath() + "/invoices?action=create" + 
                        (chargeIdParam != null && !chargeIdParam.isEmpty() ? "&chargeId=" + chargeIdParam : ""));
                return;
            }
        }

        response.sendRedirect(request.getContextPath() + "/invoices");
    }

    private void listInvoices(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String status = request.getParameter("status");
        List<Invoice> invoiceList = billingService.getInvoicesByStatus(status);

        request.setAttribute("invoices", invoiceList);
        request.setAttribute("currentStatus", (status != null && !status.isEmpty()) ? status.toUpperCase() : "ALL");
        request.setAttribute("totalPending", billingService.getTotalPendingAmount());
        request.setAttribute("totalPaid", billingService.getTotalPaidAmount());
        request.setAttribute("pendingCount", billingService.getPendingInvoiceCount());
        request.setAttribute("activeMenu", "invoices");

        request.getRequestDispatcher("/WEB-INF/views/billing/invoices.jsp").forward(request, response);
    }

    private void showCreateInvoiceForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<DemurrageCharge> uninvoiced = billingService.getUninvoicedCharges();
        request.setAttribute("uninvoicedCharges", uninvoiced);

        String chargeIdParam = request.getParameter("chargeId");
        if (chargeIdParam != null && !chargeIdParam.trim().isEmpty()) {
            try {
                int chargeId = Integer.parseInt(chargeIdParam.trim());
                DemurrageCharge selected = demurrageChargeDAO.findById(chargeId);
                request.setAttribute("selectedCharge", selected);
            } catch (NumberFormatException e) {
                logger.warn("Invalid chargeId parameter in create invoice request: {}", chargeIdParam);
            }
        }

        request.setAttribute("activeMenu", "invoices");
        request.getRequestDispatcher("/WEB-INF/views/billing/create-invoice.jsp").forward(request, response);
    }

    private void showInvoiceDetails(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/invoices");
            return;
        }

        try {
            int invoiceId = Integer.parseInt(idParam.trim());
            Invoice invoice = billingService.getInvoiceById(invoiceId);
            if (invoice == null) {
                request.getSession().setAttribute("flashError", "Invoice #" + invoiceId + " does not exist.");
                response.sendRedirect(request.getContextPath() + "/invoices");
                return;
            }

            List<Payment> payments = billingService.getPaymentsForInvoice(invoiceId);
            request.setAttribute("invoice", invoice);
            request.setAttribute("payments", payments);
            request.setAttribute("activeMenu", "invoices");

            request.getRequestDispatcher("/WEB-INF/views/billing/view-invoice.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/invoices");
        }
    }

    private void downloadPdfInvoice(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing invoice id");
            return;
        }

        try {
            int invoiceId = Integer.parseInt(idParam.trim());
            Invoice invoice = billingService.getInvoiceById(invoiceId);
            if (invoice == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Invoice not found");
                return;
            }

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", 
                    "inline; filename=\"Invoice-" + invoice.getInvoiceNumber() + ".pdf\"");

            billingService.generatePdfInvoice(invoiceId, response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            logger.error("Error generating invoice PDF stream: {}", e.getMessage(), e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error generating PDF: " + e.getMessage());
        }
    }
}
