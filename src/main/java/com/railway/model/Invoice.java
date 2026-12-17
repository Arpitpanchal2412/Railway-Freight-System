package com.railway.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private int invoiceId;
    private String invoiceNumber;
    private int chargeId;
    private String wagonNumber;
    private String wagonType;
    private String stationCode;
    private String stationName;
    private Timestamp arrivalTime;
    private Timestamp departureTime;
    private BigDecimal actualHours;
    private BigDecimal permittedFreeHours;
    private BigDecimal chargeableHours;
    private BigDecimal hourlyRate;
    private String customerName;
    private String customerGst;
    private BigDecimal demurrageAmount;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private Timestamp invoiceDate;
    private String paymentStatus; // PENDING, PAID, OVERDUE
    private Integer generatedBy;
    private String generatedByName;
    private String pdfPath;
    private Timestamp createdAt;

    public Invoice() {
    }

    public Invoice(String invoiceNumber, int chargeId, String customerName, String customerGst, 
                   BigDecimal demurrageAmount, BigDecimal taxRate, BigDecimal taxAmount, 
                   BigDecimal totalAmount, Timestamp invoiceDate, String paymentStatus, Integer generatedBy) {
        this.invoiceNumber = invoiceNumber;
        this.chargeId = chargeId;
        this.customerName = customerName;
        this.customerGst = customerGst;
        this.demurrageAmount = demurrageAmount;
        this.taxRate = taxRate;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.invoiceDate = invoiceDate;
        this.paymentStatus = paymentStatus;
        this.generatedBy = generatedBy;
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

    public int getChargeId() {
        return chargeId;
    }

    public void setChargeId(int chargeId) {
        this.chargeId = chargeId;
    }

    public String getWagonNumber() {
        return wagonNumber;
    }

    public void setWagonNumber(String wagonNumber) {
        this.wagonNumber = wagonNumber;
    }

    public String getWagonType() {
        return wagonType;
    }

    public void setWagonType(String wagonType) {
        this.wagonType = wagonType;
    }

    public String getStationCode() {
        return stationCode;
    }

    public void setStationCode(String stationCode) {
        this.stationCode = stationCode;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public Timestamp getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(Timestamp arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public Timestamp getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(Timestamp departureTime) {
        this.departureTime = departureTime;
    }

    public BigDecimal getActualHours() {
        return actualHours;
    }

    public void setActualHours(BigDecimal actualHours) {
        this.actualHours = actualHours;
    }

    public BigDecimal getPermittedFreeHours() {
        return permittedFreeHours;
    }

    public void setPermittedFreeHours(BigDecimal permittedFreeHours) {
        this.permittedFreeHours = permittedFreeHours;
    }

    public BigDecimal getChargeableHours() {
        return chargeableHours;
    }

    public void setChargeableHours(BigDecimal chargeableHours) {
        this.chargeableHours = chargeableHours;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerGst() {
        return customerGst;
    }

    public void setCustomerGst(String customerGst) {
        this.customerGst = customerGst;
    }

    public BigDecimal getDemurrageAmount() {
        return demurrageAmount;
    }

    public void setDemurrageAmount(BigDecimal demurrageAmount) {
        this.demurrageAmount = demurrageAmount;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Timestamp getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(Timestamp invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Integer getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(Integer generatedBy) {
        this.generatedBy = generatedBy;
    }

    public String getGeneratedByName() {
        return generatedByName;
    }

    public void setGeneratedByName(String generatedByName) {
        this.generatedByName = generatedByName;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isPaid() {
        return "PAID".equalsIgnoreCase(this.paymentStatus);
    }

    @Override
    public String toString() {
        return "Invoice{" +
                "invoiceId=" + invoiceId +
                ", invoiceNumber='" + invoiceNumber + '\'' +
                ", customerName='" + customerName + '\'' +
                ", demurrageAmount=" + demurrageAmount +
                ", totalAmount=" + totalAmount +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }
}
