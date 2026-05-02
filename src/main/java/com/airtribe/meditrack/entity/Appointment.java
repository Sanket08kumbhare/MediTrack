package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

import java.io.Serializable;
import java.util.Objects;


public class Appointment extends MedicalEntity implements Cloneable {

    private static final long serialVersionUID = 1L;

    private String            patientId;
    private String            doctorId;
    private String            patientName;   // denormalised for display
    private String            doctorName;
    private String            appointmentDate;  // yyyy-MM-dd HH:mm
    private String            reason;
    private AppointmentStatus status;
    private String            notes;

    public Appointment(String id, String patientId, String patientName,
                       String doctorId, String doctorName,
                       String appointmentDate, String reason) {
        super(id);
        this.patientId       = patientId;
        this.patientName     = patientName;
        this.doctorId        = doctorId;
        this.doctorName      = doctorName;
        this.appointmentDate = appointmentDate;
        this.reason          = reason;
        this.status          = AppointmentStatus.PENDING;
        this.notes           = "";
    }

    
    public String            getPatientId()       { return patientId; }
    public String            getDoctorId()        { return doctorId; }
    public String            getPatientName()     { return patientName; }
    public String            getDoctorName()      { return doctorName; }
    public String            getAppointmentDate() { return appointmentDate; }
    public String            getReason()          { return reason; }
    public AppointmentStatus getStatus()          { return status; }
    public String            getNotes()           { return notes; }

    
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public void setNotes(String notes)              { this.notes  = notes; }
    public void setAppointmentDate(String date)     { this.appointmentDate = date; }

    
    @Override
    public Appointment clone() {
        try {
            return (Appointment) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Should not happen", e);
        }
    }

   
    @Override
    public String getDisplayInfo() {
        return String.format(
                "Appt    | ID: %-10s | Patient: %-15s | Doctor: %-20s | Date: %-16s | Status: %s",
                getId(), patientName, doctorName, appointmentDate, status.getDisplayName());
    }

    @Override
    public void validate() throws InvalidDataException {
        Validator.requireNonBlank(patientId,       "Patient ID");
        Validator.requireNonBlank(doctorId,        "Doctor ID");
        Validator.requireNonBlank(appointmentDate, "Appointment Date");
        Validator.requireNonBlank(reason,          "Reason");
    }

    @Override
    public String toString() { return getDisplayInfo(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appointment)) return false;
        return getId().equals(((Appointment) o).getId());
    }

    @Override
    public int hashCode() { return Objects.hash(getId()); }
}
