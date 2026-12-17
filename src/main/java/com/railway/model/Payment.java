package com.railway.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int paymentId;
    private int invoiceId;
    private String invoiceNumber;
    private Timestamp paymentDate;
    private BigDecimal amountPaid;
    private String paymentMode; // NET_BANKING, UPI, NEFT_RTGS, CHEQUE, CASH
    private String transactionReference;
    private String status; // SUCCESS, PENDING, FAILED
    private Integer recordedBy;
    private String recordedByName;
    private String remarks;
    private Timestamp createdAt;

    public Payment() {
    }

    public Payment(int invoiceId, Timestamp paymentDate, BigDecimal amountPaid, String paymentMode, 
                   String transactionReference, String status, Integer recordedBy, String remarks) {
        this.invoiceId = invoiceId;
        this.paymentDate = paymentDate;
        this.amountPaid = amountPaid;
        this.paymentMode = paymentMode;
        this.transactionReference = transactionReference;
        this.status = status;
        this.recordedBy = recordedBy;
        this.remarks = remarks;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public Timestamp getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Timestamp paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(Integer recordedBy) {
        this.recordedBy = recordedBy;
    }

    public String getRecordedByName() {
        return recordedByName;
    }

    public void setRecordedByName(String recordedByName) {
        this.recordedByName = recordedByName;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", invoiceNumber='" + invoiceNumber + '\'' +
                ", amountPaid=" + amountPaid +
                ", paymentMode='" + paymentMode + '\'' +
                ", transactionReference='" + transactionReference + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
