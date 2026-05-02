package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

import java.util.Objects;


public class Doctor extends Person implements Searchable {

    private static final long serialVersionUID = 1L;

    private Specialization specialization;
    private double         consultationFee;
    private String         licenseNumber;
    private boolean        available;

    
    public Doctor(String id, String name, int age, String gender,
                  String phone, String email,
                  Specialization specialization, double consultationFee,
                  String licenseNumber) {
        super(id, name, age, gender, phone, email);
        this.specialization  = specialization;
        this.consultationFee = consultationFee;
        this.licenseNumber   = licenseNumber;
        this.available       = true;
    }

   
    public Specialization getSpecialization()  { return specialization; }
    public double         getConsultationFee() { return consultationFee; }
    public String         getLicenseNumber()   { return licenseNumber; }
    public boolean        isAvailable()        { return available; }

    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }

    public void setConsultationFee(double fee) throws InvalidDataException {
        Validator.requirePositiveDouble(fee, "Consultation Fee");
        this.consultationFee = fee;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    
    @Override
    public boolean matchesQuery(String query) {
        String q = query.toLowerCase();
        return getName().toLowerCase().contains(q)
                || specialization.getDisplayName().toLowerCase().contains(q)
                || licenseNumber.toLowerCase().contains(q);
    }

   
    @Override
    public String getDisplayInfo() {
        return String.format(
                "Doctor  | ID: %-10s | Name: %-20s | Spec: %-22s | Fee: ₹%-8.2f | Available: %s",
                getId(), getName(), specialization.getDisplayName(),
                consultationFee, available ? "Yes" : "No");
    }

    @Override
    public void validate() throws InvalidDataException {
        super.validate();
        if (specialization == null) throw new InvalidDataException("Specialization is required.");
        Validator.requirePositiveDouble(consultationFee, "Consultation Fee");
        Validator.requireNonBlank(licenseNumber, "License Number");
    }

    @Override
    public String toString() {
        return getDisplayInfo();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Doctor)) return false;
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
