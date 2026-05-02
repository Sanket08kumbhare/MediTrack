package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.io.Serializable;


public class Bill extends MedicalEntity {

    private static final long serialVersionUID = 1L;

    private final String appointmentId;
    private final String patientId;
    private final String patientName;
    private final double baseFee;
    private       double discount;
    private       double tax;
    private       double totalAmount;
    private       boolean paid;
    private       String  billingDate;

    public Bill(String id, String appointmentId, String patientId,
                String patientName, double baseFee, String billingDate) {
        super(id);
        this.appointmentId = appointmentId;
        this.patientId     = patientId;
        this.patientName   = patientName;
        this.baseFee       = baseFee;
        this.billingDate   = billingDate;
        this.paid          = false;
        computeAmounts();
    }

    
    protected void computeAmounts() {
        this.discount    = 0.0;
        this.tax         = baseFee * Constants.TAX_RATE;
        this.totalAmount = baseFee + tax - discount;
    }

    public void applyDiscount(double discountAmount) {
        this.discount    = discountAmount;
        this.totalAmount = baseFee + tax - discount;
    }

    public void markPaid() { this.paid = true; }

   
    public String getAppointmentId() { return appointmentId; }
    public String getPatientId()     { return patientId; }
    public String getPatientName()   { return patientName; }
    public double getBaseFee()       { return baseFee; }
    public double getDiscount()      { return discount; }
    public double getTax()           { return tax; }
    public double getTotalAmount()   { return totalAmount; }
    public boolean isPaid()          { return paid; }
    public String getBillingDate()   { return billingDate; }

    @Override
    public String getDisplayInfo() {
        return String.format(
                "Bill | ID: %-12s | Patient: %-15s | Base: ₹%-8.2f | Tax: ₹%-6.2f | Discount: ₹%-6.2f | Total: ₹%-8.2f | %s",
                getId(), patientName, baseFee, tax, discount, totalAmount,
                paid ? "PAID" : "UNPAID");
    }

    @Override
    public void validate() throws InvalidDataException {
        if (baseFee < 0) throw new InvalidDataException("Base fee cannot be negative.");
    }

    @Override
    public String toString() { return getDisplayInfo(); }
}
