package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class Patient extends Person implements Searchable, Payable, Cloneable {

    private static final long serialVersionUID = 1L;

    private String       bloodGroup;
    private String       medicalHistory;
    private List<String> allergies;       // mutable nested object — key for deep copy demo
    private double       outstandingBalance;

    
    public Patient(String id, String name, int age, String gender,
                   String phone, String email,
                   String bloodGroup, String medicalHistory) {
        super(id, name, age, gender, phone, email);
        this.bloodGroup        = bloodGroup;
        this.medicalHistory    = medicalHistory;
        this.allergies         = new ArrayList<>();
        this.outstandingBalance = 0.0;
    }

    
    public String       getBloodGroup()        { return bloodGroup; }
    public String       getMedicalHistory()    { return medicalHistory; }
    public List<String> getAllergies()         { return allergies; }
    public double       getOutstandingBalance(){ return outstandingBalance; }

    public void setBloodGroup(String bg) throws InvalidDataException {
        Validator.requireNonBlank(bg, "Blood Group");
        this.bloodGroup = bg;
    }

    public void setMedicalHistory(String history) {
        this.medicalHistory = history;
    }

    public void addAllergy(String allergy) {
        allergies.add(allergy);
    }

    public void addToBalance(double amount) {
        this.outstandingBalance += amount;
    }

    
    @Override
    public double calculatePayment(double baseAmount) {
        // Senior discount
        if (getAge() >= com.airtribe.meditrack.constants.Constants.SENIOR_AGE_CUTOFF) {
            baseAmount *= (1 - com.airtribe.meditrack.constants.Constants.DISCOUNT_RATE);
        }
        return baseAmount * (1 + com.airtribe.meditrack.constants.Constants.TAX_RATE);
    }

    @Override
    public boolean hasPendingDues() {
        return outstandingBalance > 0;
    }

    
    @Override
    public boolean matchesQuery(String query) {
        String q = query.toLowerCase();
        return getName().toLowerCase().contains(q)
                || getId().toLowerCase().contains(q)
                || (bloodGroup != null && bloodGroup.toLowerCase().contains(q));
    }

    
    @Override
    public Patient clone() {
        try {
            Patient copy = (Patient) super.clone();   // shallow copy of primitives + refs
            copy.allergies = new ArrayList<>(this.allergies); // deep copy of mutable list
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable implemented — should never reach here", e);
        }
    }

   
    @Override
    public String getDisplayInfo() {
        return String.format(
                "Patient | ID: %-10s | Name: %-20s | Age: %-3d | Blood: %-4s | Balance: ₹%.2f",
                getId(), getName(), getAge(), bloodGroup, outstandingBalance);
    }

    @Override
    public void validate() throws InvalidDataException {
        super.validate();
        Validator.requireNonBlank(bloodGroup, "Blood Group");
    }

    @Override
    public String toString() { return getDisplayInfo(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patient)) return false;
        return super.equals(o);
    }

    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
