package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.*;

import java.util.*;
import java.util.stream.Collectors;


public class AppointmentService {

    private final DataStore<Appointment>    apptStore  = new DataStore<>(Appointment::getId);
    private final DataStore<Bill>           billStore  = new DataStore<>(Bill::getId);
    private final List<AppointmentObserver> observers  = new ArrayList<>();

    
    public void addObserver(AppointmentObserver o) { observers.add(o); }
    private void notify(String msg)                { observers.forEach(o -> o.onEvent(msg)); }

    
    public Appointment bookAppointment(Patient patient, Doctor doctor,
                                       String date, String reason)
            throws InvalidDataException {
        String id = IdGenerator.getInstance().nextAppointmentId();
        Appointment appt = new Appointment(id,
                patient.getId(), patient.getName(),
                doctor.getId(), doctor.getName(),
                date, reason);
        appt.validate();
        appt.setStatus(AppointmentStatus.CONFIRMED);
        apptStore.save(appt);
        notify("[NOTIFICATION] Appointment CONFIRMED: " + patient.getName()
                + " with Dr. " + doctor.getName() + " on " + date);
        return appt;
    }

    public Appointment getAppointment(String id) throws AppointmentNotFoundException {
        return apptStore.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    public List<Appointment> getAllAppointments() {
        return apptStore.findAll();
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return apptStore.findWhere(a -> a.getPatientId().equals(patientId));
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        return apptStore.findWhere(a -> a.getDoctorId().equals(doctorId));
    }

    public void cancelAppointment(String id) throws AppointmentNotFoundException {
        Appointment appt = getAppointment(id);
        appt.setStatus(AppointmentStatus.CANCELLED);
        apptStore.save(appt);
        notify("[NOTIFICATION] Appointment CANCELLED: ID=" + id
                + " | Patient: " + appt.getPatientName());
    }

    public void completeAppointment(String id) throws AppointmentNotFoundException {
        Appointment appt = getAppointment(id);
        appt.setStatus(AppointmentStatus.COMPLETED);
        apptStore.save(appt);
        notify("[NOTIFICATION] Appointment COMPLETED: ID=" + id);
    }

   
    public Bill generateBill(Appointment appt, Doctor doctor, Patient patient,
                             BillingStrategy strategy) {
        String billId = IdGenerator.getInstance().nextBillId();
        double base   = strategy.calculateBase(doctor.getConsultationFee());
        Bill bill = new Bill(billId, appt.getId(), patient.getId(),
                patient.getName(), base, DateUtil.today());

       
        if (patient.getAge() >= com.airtribe.meditrack.constants.Constants.SENIOR_AGE_CUTOFF) {
            double discount = base * com.airtribe.meditrack.constants.Constants.DISCOUNT_RATE;
            bill.applyDiscount(discount);
        }

        billStore.save(bill);
        patient.addToBalance(bill.getTotalAmount());
        notify("[BILLING] Bill generated: " + bill.getId()
                + " | Total: ₹" + String.format("%.2f", bill.getTotalAmount()));
        return bill;
    }

    public Optional<Bill> getBill(String billId) {
        return billStore.findById(billId);
    }

    public List<Bill> getAllBills() {
        return billStore.findAll();
    }

    public List<Bill> getBillsByPatient(String patientId) {
        return billStore.findWhere(b -> b.getPatientId().equals(patientId));
    }

    
    public BillSummary getSummary(String billId) throws AppointmentNotFoundException {
        Bill bill = billStore.findById(billId)
                .orElseThrow(() -> new AppointmentNotFoundException("Bill-" + billId));
        return BillSummary.from(bill);
    }

    
    public Map<String, Long> appointmentsPerDoctor() {
        return apptStore.findAll().stream()
                .collect(Collectors.groupingBy(Appointment::getDoctorId, Collectors.counting()));
    }

   
    public double totalRevenue() {
        return billStore.findAll().stream()
                .filter(Bill::isPaid)
                .mapToDouble(Bill::getTotalAmount)
                .sum();
    }

   
    public List<Appointment> getByStatus(AppointmentStatus status) {
        return apptStore.findWhere(a -> a.getStatus() == status);
    }

    public int appointmentCount() { return apptStore.count(); }
    public int billCount()        { return billStore.count(); }

    public void loadAppointments(List<Appointment> list) {
        list.forEach(apptStore::save);
    }

    
    @FunctionalInterface
    public interface BillingStrategy {
        double calculateBase(double consultationFee);

        static BillingStrategy standard() {
            return fee -> fee;
        }

        static BillingStrategy emergency() {
            return fee -> fee * 1.5;  // 50% surcharge
        }

        static BillingStrategy insurance(double coveragePercent) {
            return fee -> fee * (1 - coveragePercent);
        }
    }
}
