package com.airtribe.meditrack.entity;

import java.io.Serializable;


public final class BillSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String billId;
    private final String patientName;
    private final double baseFee;
    private final double tax;
    private final double discount;
    private final double totalAmount;
    private final String billingDate;
    private final boolean paid;

    public BillSummary(String billId, String patientName, double baseFee,
                       double tax, double discount, double totalAmount,
                       String billingDate, boolean paid) {
        this.billId      = billId;
        this.patientName = patientName;
        this.baseFee     = baseFee;
        this.tax         = tax;
        this.discount    = discount;
        this.totalAmount = totalAmount;
        this.billingDate = billingDate;
        this.paid        = paid;
    }

    
    public static BillSummary from(Bill bill) {
        return new BillSummary(
                bill.getId(),
                bill.getPatientName(),
                bill.getBaseFee(),
                bill.getTax(),
                bill.getDiscount(),
                bill.getTotalAmount(),
                bill.getBillingDate(),
                bill.isPaid()
        );
    }

    
    public String  getBillId()      { return billId; }
    public String  getPatientName() { return patientName; }
    public double  getBaseFee()     { return baseFee; }
    public double  getTax()         { return tax; }
    public double  getDiscount()    { return discount; }
    public double  getTotalAmount() { return totalAmount; }
    public String  getBillingDate() { return billingDate; }
    public boolean isPaid()         { return paid; }

    @Override
    public String toString() {
        return String.format(
                "BillSummary[%s | %s | Base=₹%.2f | Tax=₹%.2f | Disc=₹%.2f | Total=₹%.2f | %s | %s]",
                billId, patientName, baseFee, tax, discount, totalAmount,
                billingDate, paid ? "PAID" : "UNPAID");
    }
}
