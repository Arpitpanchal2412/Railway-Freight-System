package com.railway.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.railway.dao.DemurrageChargeDAO;
import com.railway.dao.InvoiceDAO;
import com.railway.dao.PaymentDAO;
import com.railway.model.DemurrageCharge;
import com.railway.model.Invoice;
import com.railway.model.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Service managing invoicing, payment settlements, and PDF generation
 * for Indian Railways freight demurrage billings.
 */
public class BillingService {
    private static final Logger logger = LoggerFactory.getLogger(BillingService.class);

    private final InvoiceDAO invoiceDAO;
    private final PaymentDAO paymentDAO;
    private final DemurrageChargeDAO chargeDAO;

    public BillingService() {
        this.invoiceDAO = new InvoiceDAO();
        this.paymentDAO = new PaymentDAO();
        this.chargeDAO = new DemurrageChargeDAO();
    }

    public BillingService(InvoiceDAO invoiceDAO, PaymentDAO paymentDAO, DemurrageChargeDAO chargeDAO) {
        this.invoiceDAO = invoiceDAO;
        this.paymentDAO = paymentDAO;
        this.chargeDAO = chargeDAO;
    }

    /**
     * Generates a tax invoice for a verified demurrage charge.
     */
    public Invoice generateInvoice(int chargeId, String customerName, String customerGst, 
                                   BigDecimal customTaxRate, int generatedBy) {
        if (chargeId <= 0) {
            throw new IllegalArgumentException("Valid Demurrage Charge ID is required.");
        }
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer / Consignee name cannot be empty.");
        }

        // Prevent duplicate invoices for the same demurrage charge
        Invoice existing = invoiceDAO.findByChargeId(chargeId);
        if (existing != null) {
            throw new IllegalStateException("An invoice (" + existing.getInvoiceNumber() + 
                    ") has already been generated for Demurrage Charge #" + chargeId);
        }

        DemurrageCharge charge = chargeDAO.findById(chargeId);
        if (charge == null) {
            throw new IllegalArgumentException("Demurrage charge #" + chargeId + " not found.");
        }
        if (charge.getDemurrageAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cannot generate demurrage invoice for zero or negative charge.");
        }

        BigDecimal demurrageAmount = charge.getDemurrageAmount();
        BigDecimal taxRate = (customTaxRate != null && customTaxRate.compareTo(BigDecimal.ZERO) >= 0) 
                ? customTaxRate.setScale(2, RoundingMode.HALF_UP) 
                : new BigDecimal("18.00");

        BigDecimal taxAmount = demurrageAmount.multiply(taxRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = demurrageAmount.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        String invoiceNumber = invoiceDAO.generateNextInvoiceNumber();

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setChargeId(chargeId);
        invoice.setCustomerName(customerName.trim());
        invoice.setCustomerGst(customerGst != null ? customerGst.trim().toUpperCase() : "");
        invoice.setDemurrageAmount(demurrageAmount);
        invoice.setTaxRate(taxRate);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(totalAmount);
        invoice.setInvoiceDate(new Timestamp(System.currentTimeMillis()));
        invoice.setPaymentStatus("PENDING");
        invoice.setGeneratedBy(generatedBy > 0 ? generatedBy : null);

        boolean created = invoiceDAO.create(invoice);
        if (!created) {
            throw new RuntimeException("Failed to persist invoice to database.");
        }

        logger.info("Successfully generated Invoice {} for Demurrage Charge #{}, Total: ₹{}", 
                invoiceNumber, chargeId, totalAmount);
        return invoiceDAO.findById(invoice.getInvoiceId());
    }

    /**
     * Records a payment receipt and updates invoice status to PAID.
     */
    public Payment recordPayment(int invoiceId, BigDecimal amountPaid, String paymentMode, 
                                 String transactionRef, int recordedBy, String remarks) {
        if (invoiceId <= 0) {
            throw new IllegalArgumentException("Valid Invoice ID is required.");
        }
        Invoice invoice = invoiceDAO.findById(invoiceId);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice #" + invoiceId + " does not exist.");
        }
        if ("PAID".equalsIgnoreCase(invoice.getPaymentStatus())) {
            throw new IllegalStateException("Invoice " + invoice.getInvoiceNumber() + " is already marked as PAID.");
        }
        if (amountPaid == null || amountPaid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (transactionRef == null || transactionRef.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction reference number is required.");
        }
        if (paymentDAO.isReferenceTaken(transactionRef.trim())) {
            throw new IllegalStateException("Transaction reference '" + transactionRef.trim() + "' has already been recorded.");
        }

        Payment payment = new Payment();
        payment.setInvoiceId(invoiceId);
        payment.setPaymentDate(new Timestamp(System.currentTimeMillis()));
        payment.setAmountPaid(amountPaid.setScale(2, RoundingMode.HALF_UP));
        payment.setPaymentMode(paymentMode != null ? paymentMode.trim().toUpperCase() : "NET_BANKING");
        payment.setTransactionReference(transactionRef.trim());
        payment.setStatus("SUCCESS");
        payment.setRecordedBy(recordedBy > 0 ? recordedBy : null);
        payment.setRemarks(remarks != null ? remarks.trim() : "Settlement for " + invoice.getInvoiceNumber());

        boolean created = paymentDAO.create(payment);
        if (!created) {
            throw new RuntimeException("Failed to record payment in database.");
        }

        // Update invoice payment status to PAID
        invoiceDAO.updatePaymentStatus(invoiceId, "PAID");

        logger.info("Recorded payment #{} of ₹{} for Invoice {} (Ref: {})", 
                payment.getPaymentId(), amountPaid, invoice.getInvoiceNumber(), transactionRef);
        return payment;
    }

    public Invoice getInvoiceById(int invoiceId) {
        return invoiceDAO.findById(invoiceId);
    }

    public Invoice getInvoiceByNumber(String invoiceNumber) {
        return invoiceDAO.findByInvoiceNumber(invoiceNumber);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceDAO.findAll();
    }

    public List<Invoice> getInvoicesByStatus(String status) {
        if (status == null || status.trim().isEmpty() || "ALL".equalsIgnoreCase(status)) {
            return invoiceDAO.findAll();
        }
        return invoiceDAO.findByPaymentStatus(status.trim().toUpperCase());
    }

    public List<DemurrageCharge> getUninvoicedCharges() {
        return chargeDAO.findUninvoiced();
    }

    public List<Payment> getAllPayments() {
        return paymentDAO.findAll();
    }

    public List<Payment> getPaymentsForInvoice(int invoiceId) {
        return paymentDAO.findByInvoiceId(invoiceId);
    }

    public int getPendingInvoiceCount() {
        return invoiceDAO.countPendingInvoices();
    }

    public BigDecimal getTotalPendingAmount() {
        return invoiceDAO.getTotalPendingAmount();
    }

    public BigDecimal getTotalPaidAmount() {
        return invoiceDAO.getTotalPaidAmount();
    }

    /**
     * Generates a PDF Tax Invoice / Demurrage Demand Note using OpenPDF.
     */
    public void generatePdfInvoice(int invoiceId, OutputStream out) throws Exception {
        Invoice invoice = invoiceDAO.findById(invoiceId);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice #" + invoiceId + " not found.");
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy HH:mm");
        SimpleDateFormat dateOnlyFormat = new SimpleDateFormat("dd-MMM-yyyy");

        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter writer = PdfWriter.getInstance(document, out);
        document.open();

        // Color definitions matching railway enterprise palette
        Color navyColor = new Color(15, 23, 42);       // #0f172a
        Color primaryBlue = new Color(30, 58, 138);   // #1e3a8a
        Color slateHeader = new Color(241, 245, 249); // #f1f5f9
        Color slateBorder = new Color(203, 213, 225); // #cbd5e1
        Color darkText = new Color(30, 41, 59);       // #1e293b
        Color greenStatus = new Color(22, 101, 52);   // #166534
        Color amberStatus = new Color(180, 83, 9);    // #b45309

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, navyColor);
        Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);
        Font sectionTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, primaryBlue);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, darkText);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 9, darkText);
        Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.DARK_GRAY);

        // 1. Header Table (Logo / Ministry Info left, Invoice Details right)
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{65f, 35f});

        PdfPCell leftHeader = new PdfPCell();
        leftHeader.setBorder(Rectangle.NO_BORDER);
        leftHeader.addElement(new Paragraph("INDIAN RAILWAYS FREIGHT OPERATIONS", titleFont));
        leftHeader.addElement(new Paragraph("Ministry of Railways, Government of India\nFreight Operations Information System (FOIS) | Commercial Billing Division", subTitleFont));
        headerTable.addCell(leftHeader);

        PdfPCell rightHeader = new PdfPCell();
        rightHeader.setBorder(Rectangle.NO_BORDER);
        rightHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph invHeading = new Paragraph("TAX INVOICE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, primaryBlue));
        invHeading.setAlignment(Element.ALIGN_RIGHT);
        rightHeader.addElement(invHeading);

        Paragraph invNum = new Paragraph("No: " + invoice.getInvoiceNumber(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, darkText));
        invNum.setAlignment(Element.ALIGN_RIGHT);
        rightHeader.addElement(invNum);

        Paragraph invDt = new Paragraph("Date: " + dateOnlyFormat.format(invoice.getInvoiceDate()), normalFont);
        invDt.setAlignment(Element.ALIGN_RIGHT);
        rightHeader.addElement(invDt);

        boolean isPaid = "PAID".equalsIgnoreCase(invoice.getPaymentStatus());
        Paragraph invStatus = new Paragraph("STATUS: " + invoice.getPaymentStatus(), 
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, isPaid ? greenStatus : amberStatus));
        invStatus.setAlignment(Element.ALIGN_RIGHT);
        rightHeader.addElement(invStatus);

        headerTable.addCell(rightHeader);
        document.add(headerTable);

        // Divider
        LineSeparator sep = new LineSeparator(1.5f, 100, slateBorder, Element.ALIGN_CENTER, -2);
        document.add(new Chunk(sep));
        document.add(new Paragraph(" "));

        // 2. Billing & Station Details Table
        PdfPTable partyTable = new PdfPTable(2);
        partyTable.setWidthPercentage(100);
        partyTable.setWidths(new float[]{50f, 50f});

        PdfPCell billToCell = new PdfPCell();
        billToCell.setBackgroundColor(slateHeader);
        billToCell.setBorderColor(slateBorder);
        billToCell.setPadding(8f);
        billToCell.addElement(new Paragraph("BILLED TO / CONSIGNOR-CONSIGNEE", sectionTitleFont));
        billToCell.addElement(new Paragraph(invoice.getCustomerName(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, darkText)));
        billToCell.addElement(new Paragraph("GSTIN / UID: " + (invoice.getCustomerGst() != null && !invoice.getCustomerGst().isEmpty() ? invoice.getCustomerGst() : "UNREGISTERED"), normalFont));
        billToCell.addElement(new Paragraph("Generated By: " + (invoice.getGeneratedByName() != null ? invoice.getGeneratedByName() : "System / Yard Operator"), smallFont));
        partyTable.addCell(billToCell);

        PdfPCell yardCell = new PdfPCell();
        yardCell.setBackgroundColor(slateHeader);
        yardCell.setBorderColor(slateBorder);
        yardCell.setPadding(8f);
        yardCell.addElement(new Paragraph("TERMINAL / YARD LOCATION", sectionTitleFont));
        yardCell.addElement(new Paragraph(invoice.getStationName() + " (" + invoice.getStationCode() + ")", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, darkText)));
        yardCell.addElement(new Paragraph("Demand Reference: Demurrage Charge ID #" + invoice.getChargeId(), normalFont));
        yardCell.addElement(new Paragraph("Billing Authority: Senior Divisional Commercial Manager (Sr. DCM)", smallFont));
        partyTable.addCell(yardCell);

        document.add(partyTable);
        document.add(new Paragraph(" "));

        // 3. Wagon Movement & Dwell Details Table
        PdfPTable wagonTable = new PdfPTable(4);
        wagonTable.setWidthPercentage(100);
        wagonTable.setWidths(new float[]{25f, 25f, 25f, 25f});

        addTableHeader(wagonTable, "Wagon Number", slateHeader, slateBorder, boldFont);
        addTableHeader(wagonTable, "Wagon Type", slateHeader, slateBorder, boldFont);
        addTableHeader(wagonTable, "Arrival Timestamp", slateHeader, slateBorder, boldFont);
        addTableHeader(wagonTable, "Departure Timestamp", slateHeader, slateBorder, boldFont);

        addTableCell(wagonTable, invoice.getWagonNumber() != null ? invoice.getWagonNumber() : "N/A", slateBorder, normalFont, Element.ALIGN_CENTER);
        addTableCell(wagonTable, invoice.getWagonType() != null ? invoice.getWagonType() : "N/A", slateBorder, normalFont, Element.ALIGN_CENTER);
        addTableCell(wagonTable, invoice.getArrivalTime() != null ? dateFormat.format(invoice.getArrivalTime()) : "N/A", slateBorder, normalFont, Element.ALIGN_CENTER);
        addTableCell(wagonTable, invoice.getDepartureTime() != null ? dateFormat.format(invoice.getDepartureTime()) : "N/A", slateBorder, normalFont, Element.ALIGN_CENTER);

        document.add(wagonTable);
        document.add(new Paragraph(" "));

        // 4. Demurrage Calculation Breakdown Table
        PdfPTable calcTable = new PdfPTable(5);
        calcTable.setWidthPercentage(100);
        calcTable.setWidths(new float[]{30f, 17f, 18f, 17f, 18f});

        addTableHeader(calcTable, "Particulars / Item", slateHeader, slateBorder, boldFont);
        addTableHeader(calcTable, "Actual Dwell", slateHeader, slateBorder, boldFont);
        addTableHeader(calcTable, "Free Hours", slateHeader, slateBorder, boldFont);
        addTableHeader(calcTable, "Chargeable Excess", slateHeader, slateBorder, boldFont);
        addTableHeader(calcTable, "Rate / Hour", slateHeader, slateBorder, boldFont);

        addTableCell(calcTable, "Wagon Detention / Yard Dwell Charges", slateBorder, normalFont, Element.ALIGN_LEFT);
        addTableCell(calcTable, (invoice.getActualHours() != null ? invoice.getActualHours().toString() : "0.00") + " hrs", slateBorder, normalFont, Element.ALIGN_RIGHT);
        addTableCell(calcTable, (invoice.getPermittedFreeHours() != null ? invoice.getPermittedFreeHours().toString() : "0.00") + " hrs", slateBorder, normalFont, Element.ALIGN_RIGHT);
        addTableCell(calcTable, (invoice.getChargeableHours() != null ? invoice.getChargeableHours().toString() : "0.00") + " hrs", slateBorder, boldFont, Element.ALIGN_RIGHT);
        addTableCell(calcTable, "Rs. " + (invoice.getHourlyRate() != null ? invoice.getHourlyRate().toString() : "0.00"), slateBorder, normalFont, Element.ALIGN_RIGHT);

        document.add(calcTable);
        document.add(new Paragraph(" "));

        // 5. Financial Summary & Tax Breakdown Table
        PdfPTable summaryTable = new PdfPTable(2);
        summaryTable.setWidthPercentage(50);
        summaryTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
        summaryTable.setWidths(new float[]{60f, 40f});

        addSummaryRow(summaryTable, "Base Demurrage Charge:", "Rs. " + invoice.getDemurrageAmount(), slateBorder, normalFont, normalFont);
        BigDecimal halfTax = invoice.getTaxAmount().divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
        addSummaryRow(summaryTable, "CGST (9.00%):", "Rs. " + halfTax, slateBorder, normalFont, normalFont);
        addSummaryRow(summaryTable, "SGST (9.00%):", "Rs. " + (invoice.getTaxAmount().subtract(halfTax)), slateBorder, normalFont, normalFont);
        addSummaryRow(summaryTable, "Total GST (" + invoice.getTaxRate() + "%):", "Rs. " + invoice.getTaxAmount(), slateBorder, boldFont, boldFont);

        // Grand Total row highlighted
        PdfPCell totalLabel = new PdfPCell(new Phrase("TOTAL AMOUNT PAYABLE:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
        totalLabel.setBackgroundColor(primaryBlue);
        totalLabel.setBorderColor(primaryBlue);
        totalLabel.setPadding(6f);
        summaryTable.addCell(totalLabel);

        PdfPCell totalVal = new PdfPCell(new Phrase("Rs. " + invoice.getTotalAmount(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE)));
        totalVal.setBackgroundColor(primaryBlue);
        totalVal.setBorderColor(primaryBlue);
        totalVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalVal.setPadding(6f);
        summaryTable.addCell(totalVal);

        document.add(summaryTable);
        document.add(new Paragraph(" "));

        // 6. Payment Settlement Status if Paid
        List<Payment> payments = paymentDAO.findByInvoiceId(invoiceId);
        if (payments != null && !payments.isEmpty()) {
            Payment p = payments.get(0);
            PdfPTable receiptTable = new PdfPTable(4);
            receiptTable.setWidthPercentage(100);
            receiptTable.setWidths(new float[]{25f, 25f, 25f, 25f});

            addTableHeader(receiptTable, "Settlement Mode", slateHeader, slateBorder, boldFont);
            addTableHeader(receiptTable, "Transaction Reference", slateHeader, slateBorder, boldFont);
            addTableHeader(receiptTable, "Settlement Date", slateHeader, slateBorder, boldFont);
            addTableHeader(receiptTable, "Settled Amount", slateHeader, slateBorder, boldFont);

            addTableCell(receiptTable, p.getPaymentMode(), slateBorder, normalFont, Element.ALIGN_CENTER);
            addTableCell(receiptTable, p.getTransactionReference(), slateBorder, normalFont, Element.ALIGN_CENTER);
            addTableCell(receiptTable, p.getPaymentDate() != null ? dateFormat.format(p.getPaymentDate()) : "N/A", slateBorder, normalFont, Element.ALIGN_CENTER);
            addTableCell(receiptTable, "Rs. " + p.getAmountPaid(), slateBorder, boldFont, Element.ALIGN_RIGHT);

            document.add(receiptTable);
            document.add(new Paragraph(" "));
        }

        // 7. Terms & Official Signatory Box
        PdfPTable footerTable = new PdfPTable(2);
        footerTable.setWidthPercentage(100);
        footerTable.setWidths(new float[]{65f, 35f});

        PdfPCell termsCell = new PdfPCell();
        termsCell.setBorder(Rectangle.NO_BORDER);
        termsCell.addElement(new Paragraph("Statutory Terms & Demurrage Rules:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, darkText)));
        termsCell.addElement(new Paragraph("1. Demurrage charged in accordance with Section 30 of The Railways Act, 1989.\n" +
                "2. Chargeable hours calculated after standard permitted free time expiration.\n" +
                "3. Remittances must be cleared prior to rake release or gate-pass issuance.\n" +
                "4. This is a computer-verified demand note generated under the FOIS portal.", smallFont));
        footerTable.addCell(termsCell);

        PdfPCell signCell = new PdfPCell();
        signCell.setBorder(Rectangle.NO_BORDER);
        signCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph signLine = new Paragraph("\n\n___________________________________\nAuthorized Signatory / Goods Supervisor\nNorthern / Central Railway Commercial Office", smallFont);
        signLine.setAlignment(Element.ALIGN_RIGHT);
        signCell.addElement(signLine);
        footerTable.addCell(signCell);

        document.add(footerTable);

        document.close();
        writer.close();
    }

    private void addTableHeader(PdfPTable table, String headerTitle, Color bg, Color border, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(headerTitle, font));
        cell.setBackgroundColor(bg);
        cell.setBorderColor(border);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5f);
        table.addCell(cell);
    }

    private void addTableCell(PdfPTable table, String text, Color border, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderColor(border);
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(5f);
        table.addCell(cell);
    }

    private void addSummaryRow(PdfPTable table, String label, String value, Color border, Font labelFont, Font valFont) {
        PdfPCell lCell = new PdfPCell(new Phrase(label, labelFont));
        lCell.setBorderColor(border);
        lCell.setPadding(4f);
        table.addCell(lCell);

        PdfPCell vCell = new PdfPCell(new Phrase(value, valFont));
        vCell.setBorderColor(border);
        vCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        vCell.setPadding(4f);
        table.addCell(vCell);
    }
}
