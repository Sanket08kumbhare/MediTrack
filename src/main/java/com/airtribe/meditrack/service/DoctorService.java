package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.*;
import java.util.stream.Collectors;


public class DoctorService {

    private final DataStore<Doctor>      store       = new DataStore<>(Doctor::getId);
    private final List<AppointmentObserver> observers = new ArrayList<>();

    
    public void addObserver(AppointmentObserver observer) {
        observers.add(observer);
    }

    private void notify(String message) {
        observers.forEach(o -> o.onEvent(message));
    }

    
    public Doctor addDoctor(String name, int age, String gender, String phone,
                            String email, Specialization specialization,
                            double fee, String license) throws InvalidDataException {
        String id = IdGenerator.getInstance().nextDoctorId();
        Doctor doc = new Doctor(id, name, age, gender, phone, email, specialization, fee, license);
        doc.validate();
        store.save(doc);
        notify("[EVENT] New doctor added: " + name + " (" + specialization.getDisplayName() + ")");
        return doc;
    }

    public Optional<Doctor> findById(String id) {
        return store.findById(id);
    }

    public List<Doctor> getAllDoctors() {
        return store.findAll();
    }

    public boolean deleteDoctor(String id) {
        boolean removed = store.deleteById(id);
        if (removed) notify("[EVENT] Doctor removed: ID=" + id);
        return removed;
    }

    public void updateDoctor(Doctor doctor) throws InvalidDataException {
        doctor.validate();
        store.save(doctor);
    }

   

    
    public List<Doctor> searchDoctor(String name) {
        return store.findWhere(d -> d.getName().toLowerCase().contains(name.toLowerCase()));
    }

    
    public List<Doctor> searchDoctor(Specialization specialization) {
        return store.findWhere(d -> d.getSpecialization() == specialization);
    }

    
    public List<Doctor> searchDoctor(double maxFee) {
        return store.findWhere(d -> d.getConsultationFee() <= maxFee);
    }

    
    public List<Doctor> search(String query) {
        return store.findWhere(d -> d.matchesQuery(query));
    }

    
    public List<Doctor> filterBySpecialization(Specialization spec) {
        return store.findAll().stream()
                .filter(d -> d.getSpecialization() == spec && d.isAvailable())
                .collect(Collectors.toList());
    }

   
    public double averageFee() {
        return store.findAll().stream()
                .mapToDouble(Doctor::getConsultationFee)
                .average()
                .orElse(0.0);
    }

   
    public List<Doctor> getDoctorsSortedByFee() {
        return store.findAll().stream()
                .sorted(Comparator.comparingDouble(Doctor::getConsultationFee))
                .collect(Collectors.toList());
    }

    
    public Map<Specialization, Long> getDoctorCountBySpecialization() {
        return store.findAll().stream()
                .collect(Collectors.groupingBy(Doctor::getSpecialization, Collectors.counting()));
    }

    public int count() { return store.count(); }

    
    public void loadAll(List<Doctor> doctors) {
        doctors.forEach(store::save);
    }

    public List<Doctor> getAvailableDoctors() {
        return store.findWhere(Doctor::isAvailable);
    }
}
