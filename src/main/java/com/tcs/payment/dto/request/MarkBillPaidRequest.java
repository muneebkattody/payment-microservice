package com.tcs.payment.dto.request;

import java.time.LocalDateTime;

public class MarkBillPaidRequest {

    private String paymentReference;
    private Double paidAmount;
    private String paidAt; // ISO datetime string

    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
    public Double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(Double paidAmount) { this.paidAmount = paidAmount; }
    public String getPaidAt() { return paidAt; }
    public void setPaidAt(String paidAt) { this.paidAt = paidAt; }
}
