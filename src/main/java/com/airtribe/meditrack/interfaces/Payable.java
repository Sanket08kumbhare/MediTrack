package com.airtribe.meditrack.interfaces;


public interface Payable {

    
    double calculatePayment(double baseAmount);

   
    boolean hasPendingDues();

   
    default String getPaymentSummary(double baseAmount) {
        return String.format("Payment due: ₹%.2f", calculatePayment(baseAmount));
    }
}
