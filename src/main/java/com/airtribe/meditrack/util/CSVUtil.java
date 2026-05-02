package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;


public final class CSVUtil {

    private CSVUtil() {}

   

    public static void writeDoctors(List<Doctor> doctors) throws IOException {
        ensureDataDir();
        try (PrintWriter pw = new PrintWriter(new FileWriter(Constants.DOCTORS_CSV))) {
            pw.println("id,name,age,gender,phone,email,specialization,fee,license,available");
            for (Doctor d : doctors) {
                pw.printf("%s,%s,%d,%s,%s,%s,%s,%.2f,%s,%b%n",
                        d.getId(), d.getName(), d.getAge(), d.getGender(),
                        d.getPhone(), d.getEmail(),
                        d.getSpecialization().name(), d.getConsultationFee(),
                        d.getLicenseNumber(), d.isAvailable());
            }
        }
        System.out.println("[CSVUtil] Doctors saved to " + Constants.DOCTORS_CSV);
    }

    public static void writePatients(List<Patient> patients) throws IOException {
        ensureDataDir();
        try (PrintWriter pw = new PrintWriter(new FileWriter(Constants.PATIENTS_CSV))) {
            pw.println("id,name,age,gender,phone,email,bloodGroup,medicalHistory,balance");
            for (Patient p : patients) {
                pw.printf("%s,%s,%d,%s,%s,%s,%s,%s,%.2f%n",
                        p.getId(), p.getName(), p.getAge(), p.getGender(),
                        p.getPhone(), p.getEmail(),
                        p.getBloodGroup(), escapeComma(p.getMedicalHistory()),
                        p.getOutstandingBalance());
            }
        }
        System.out.println("[CSVUtil] Patients saved to " + Constants.PATIENTS_CSV);
    }

    public static void writeAppointments(List<Appointment> appts) throws IOException {
        ensureDataDir();
        try (PrintWriter pw = new PrintWriter(new FileWriter(Constants.APPOINTMENTS_CSV))) {
            pw.println("id,patientId,patientName,doctorId,doctorName,date,reason,status");
            for (Appointment a : appts) {
                pw.printf("%s,%s,%s,%s,%s,%s,%s,%s%n",
                        a.getId(), a.getPatientId(), a.getPatientName(),
                        a.getDoctorId(), a.getDoctorName(),
                        a.getAppointmentDate(), escapeComma(a.getReason()),
                        a.getStatus().name());
            }
        }
        System.out.println("[CSVUtil] Appointments saved to " + Constants.APPOINTMENTS_CSV);
    }

    

    public static List<Doctor> readDoctors() throws IOException {
        List<Doctor> list = new ArrayList<>();
        File f = new File(Constants.DOCTORS_CSV);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 10) continue;
                Specialization spec = Specialization.fromString(p[6]);
                if (spec == null) spec = Specialization.GENERAL_PHYSICIAN;
                Doctor d = new Doctor(p[0], p[1], Integer.parseInt(p[2]), p[3],
                        p[4], p[5], spec,
                        Double.parseDouble(p[7]), p[8]);
                d.setAvailable(Boolean.parseBoolean(p[9]));
                list.add(d);
            }
        }
        System.out.println("[CSVUtil] Loaded " + list.size() + " doctors.");
        return list;
    }

    public static List<Patient> readPatients() throws IOException {
        List<Patient> list = new ArrayList<>();
        File f = new File(Constants.PATIENTS_CSV);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 9) continue;
                Patient pt = new Patient(p[0], p[1], Integer.parseInt(p[2]), p[3],
                        p[4], p[5], p[6], p[7]);
                pt.addToBalance(Double.parseDouble(p[8]));
                list.add(pt);
            }
        }
        System.out.println("[CSVUtil] Loaded " + list.size() + " patients.");
        return list;
    }

    public static List<Appointment> readAppointments() throws IOException {
        List<Appointment> list = new ArrayList<>();
        File f = new File(Constants.APPOINTMENTS_CSV);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 8) continue;
                Appointment a = new Appointment(p[0], p[1], p[2], p[3], p[4], p[5], p[6]);
                a.setStatus(AppointmentStatus.fromString(p[7]));
                list.add(a);
            }
        }
        System.out.println("[CSVUtil] Loaded " + list.size() + " appointments.");
        return list;
    }

   

    private static void ensureDataDir() {
        File dir = new File(Constants.DATA_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    /** Wraps a value in quotes if it contains a comma. */
    private static String escapeComma(String value) {
        if (value == null) return "";
        return value.contains(",") ? "\"" + value + "\"" : value;
    }
}
