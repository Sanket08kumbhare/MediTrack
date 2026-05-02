package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;

import java.util.*;
import java.util.stream.Collectors;


public class PatientService {

    private final DataStore<Patient>      store     = new DataStore<>(Patient::getId);
    private final List<AppointmentObserver> observers = new ArrayList<>();

    public void addObserver(AppointmentObserver o) { observers.add(o); }
    private void notify(String msg)                { observers.forEach(o -> o.onEvent(msg)); }

    

    public Patient addPatient(String name, int age, String gender, String phone,
                              String email, String bloodGroup, String medicalHistory)
            throws InvalidDataException {
        String id = IdGenerator.getInstance().nextPatientId();
        Patient p = new Patient(id, name, age, gender, phone, email, bloodGroup, medicalHistory);
        p.validate();
        store.save(p);
        notify("[EVENT] New patient registered: " + name);
        return p;
    }

    public Optional<Patient> findById(String id) {
        return store.findById(id);
    }

    public List<Patient> getAllPatients() {
        return store.findAll();
    }

    public boolean deletePatient(String id) {
        return store.deleteById(id);
    }

    public void updatePatient(Patient patient) throws InvalidDataException {
        patient.validate();
        store.save(patient);
    }

    
    public List<Patient> searchPatient(String name) {
        return store.findWhere(p -> p.getName().toLowerCase().contains(name.toLowerCase()));
    }

    
    public Optional<Patient> searchPatient(String id, boolean exactId) {
        if (exactId) return store.findById(id);
        return store.findWhere(p -> p.getId().equalsIgnoreCase(id)).stream().findFirst();
    }

    
    public List<Patient> searchPatient(int age) {
        return store.findWhere(p -> p.getAge() == age);
    }

   
    public List<Patient> search(String query) {
        return store.findWhere(p -> p.matchesQuery(query));
    }

   
    public Patient deepClone(String patientId) {
        return store.findById(patientId)
                .map(Patient::clone)
                .orElseThrow(() -> new NoSuchElementException("Patient not found: " + patientId));
    }

    

    public List<Patient> getPatientsWithBalance() {
        return store.findAll().stream()
                .filter(Patient::hasPendingDues)
                .collect(Collectors.toList());
    }

    public double averageAge() {
        return store.findAll().stream()
                .mapToInt(Patient::getAge)
                .average()
                .orElse(0.0);
    }

    public int count() { return store.count(); }

    public void loadAll(List<Patient> patients) {
        patients.forEach(store::save);
    }
}
