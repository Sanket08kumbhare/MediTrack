package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.*;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.service.AppointmentService.BillingStrategy;
import com.airtribe.meditrack.util.*;

import java.io.IOException;
import java.util.*;


public class Main {

    private static final DoctorService      doctorService      = new DoctorService();
    private static final PatientService     patientService     = new PatientService();
    private static final AppointmentService appointmentService = new AppointmentService();
    private static final Scanner            scanner            = new Scanner(System.in);

    
    static {
        AppointmentObserver consoleObserver = msg -> System.out.println("\n  *** " + msg + " ***\n");
        doctorService.addObserver(consoleObserver);
        patientService.addObserver(consoleObserver);
        appointmentService.addObserver(consoleObserver);
    }

    public static void main(String[] args) {
        printBanner();

        
        if (args.length > 0 && args[0].equalsIgnoreCase("--loadData")) {
            loadData();
        } else {
            seedDemoData();
        }

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1  -> doctorMenu();
                case 2  -> patientMenu();
                case 3  -> appointmentMenu();
                case 4  -> billingMenu();
                case 5  -> searchMenu();
                case 6  -> analyticsMenu();
                case 7  -> aiMenu();
                case 8  -> saveData();
                case 9  -> demoAdvancedOOP();
                case 0  -> { running = false; System.out.println("\nGoodbye! Stay healthy. 👋"); }
                default -> System.out.println("Invalid choice.");
            }
        }
        scanner.close();
    }

     
    private static void printMainMenu() {
        System.out.println("""

            MediTrack Main Menu
            1. Doctor Management
            2. Patient Management
            3. Appointment Management
            4. Billing
            5. Search
            6. Analytics
            7. AI Doctor Recommendation
            8. Save Data
            9. Demo Advanced OOP Concepts
            0. Exit

               """);
    }

   

    private static void doctorMenu() {
        System.out.println("\n--- Doctor Management ---");
        System.out.println("1. Add Doctor  2. List Doctors  3. Update Fee  4. Delete Doctor  0. Back");
        int c = readInt("Choice: ");
        try {
            switch (c) {
                case 1 -> addDoctor();
                case 2 -> listDoctors();
                case 3 -> updateDoctorFee();
                case 4 -> deleteDoctor();
            }
        } catch (InvalidDataException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void addDoctor() throws InvalidDataException {
        System.out.println("\n-- Add Doctor --");
        String name    = readString("Name: ");
        int    age     = readInt("Age: ");
        String gender  = readString("Gender (M/F/Other): ");
        String phone   = readString("Phone (10 digits): ");
        String email   = readString("Email: ");
        System.out.println("Specializations: " + Arrays.toString(Specialization.values()));
        String specStr = readString("Specialization: ");
        Specialization spec = Specialization.fromString(specStr);
        if (spec == null) { System.out.println("Invalid specialization. Using GENERAL_PHYSICIAN."); spec = Specialization.GENERAL_PHYSICIAN; }
        double fee     = readDouble("Consultation Fee (₹): ");
        String license = readString("License Number: ");
        Doctor doc = doctorService.addDoctor(name, age, gender, phone, email, spec, fee, license);
        System.out.println("Doctor added: " + doc.getDisplayInfo());
    }

    private static void listDoctors() {
        List<Doctor> docs = doctorService.getAllDoctors();
        if (docs.isEmpty()) { System.out.println("No doctors found."); return; }
        System.out.println("\n--- Doctors (" + docs.size() + ") ---");
        docs.forEach(d -> System.out.println(d.getDisplayInfo()));
    }

    private static void updateDoctorFee() throws InvalidDataException {
        String id  = readString("Doctor ID: ");
        double fee = readDouble("New Fee (₹): ");
        doctorService.findById(id).ifPresentOrElse(d -> {
            try { d.setConsultationFee(fee); doctorService.updateDoctor(d);
                System.out.println("Fee updated."); }
            catch (InvalidDataException e) { System.out.println("[ERROR] " + e.getMessage()); }
        }, () -> System.out.println("Doctor not found."));
    }

    private static void deleteDoctor() {
        String id = readString("Doctor ID to delete: ");
        System.out.println(doctorService.deleteDoctor(id) ? "Deleted." : "Not found.");
    }


    private static void patientMenu() {
        System.out.println("\n--- Patient Management ---");
        System.out.println("1. Register Patient  2. List Patients  3. View Patient  4. Delete Patient  0. Back");
        int c = readInt("Choice: ");
        try {
            switch (c) {
                case 1 -> addPatient();
                case 2 -> listPatients();
                case 3 -> viewPatient();
                case 4 -> deletePatient();
            }
        } catch (InvalidDataException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void addPatient() throws InvalidDataException {
        System.out.println("\n-- Register Patient --");
        String name    = readString("Name: ");
        int    age     = readInt("Age: ");
        String gender  = readString("Gender: ");
        String phone   = readString("Phone (10 digits): ");
        String email   = readString("Email: ");
        String blood   = readString("Blood Group: ");
        String history = readString("Medical History (or press Enter): ");
        Patient p = patientService.addPatient(name, age, gender, phone, email, blood, history);
        System.out.println("Patient registered: " + p.getDisplayInfo());
    }

    private static void listPatients() {
        List<Patient> list = patientService.getAllPatients();
        if (list.isEmpty()) { System.out.println("No patients."); return; }
        System.out.println("\n--- Patients (" + list.size() + ") ---");
        list.forEach(p -> System.out.println(p.getDisplayInfo()));
    }

    private static void viewPatient() {
        String id = readString("Patient ID: ");
        patientService.findById(id).ifPresentOrElse(
                p -> System.out.println(p.getDisplayInfo()),
                () -> System.out.println("Patient not found."));
    }

    private static void deletePatient() {
        String id = readString("Patient ID to delete: ");
        System.out.println(patientService.deletePatient(id) ? "Deleted." : "Not found.");
    }

    
    private static void appointmentMenu() {
        System.out.println("\n--- Appointment Management ---");
        System.out.println("1. Book  2. List All  3. List by Patient  4. List by Doctor  5. Cancel  6. Complete  0. Back");
        int c = readInt("Choice: ");
        try {
            switch (c) {
                case 1 -> bookAppointment();
                case 2 -> listAppointments();
                case 3 -> listByPatient();
                case 4 -> listByDoctor();
                case 5 -> cancelAppointment();
                case 6 -> completeAppointment();
            }
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void bookAppointment() throws InvalidDataException {
        String pid = readString("Patient ID: ");
        String did = readString("Doctor ID: ");
        String date= readString("Date (yyyy-MM-dd): ");
        String rsn = readString("Reason: ");

        Optional<Patient> pat = patientService.findById(pid);
        Optional<Doctor>  doc = doctorService.findById(did);

        if (pat.isEmpty()) { System.out.println("Patient not found."); return; }
        if (doc.isEmpty()) { System.out.println("Doctor not found."); return; }

        Appointment appt = appointmentService.bookAppointment(pat.get(), doc.get(), date, rsn);
        System.out.println("Booked: " + appt.getDisplayInfo());
    }

    private static void listAppointments() {
        List<Appointment> list = appointmentService.getAllAppointments();
        if (list.isEmpty()) { System.out.println("No appointments."); return; }
        list.forEach(a -> System.out.println(a.getDisplayInfo()));
    }

    private static void listByPatient() {
        String pid  = readString("Patient ID: ");
        List<Appointment> list = appointmentService.getAppointmentsByPatient(pid);
        list.forEach(a -> System.out.println(a.getDisplayInfo()));
    }

    private static void listByDoctor() {
        String did = readString("Doctor ID: ");
        appointmentService.getAppointmentsByDoctor(did)
                .forEach(a -> System.out.println(a.getDisplayInfo()));
    }

    private static void cancelAppointment() throws AppointmentNotFoundException {
        String id = readString("Appointment ID to cancel: ");
        appointmentService.cancelAppointment(id);
        System.out.println("Appointment cancelled.");
    }

    private static void completeAppointment() throws AppointmentNotFoundException {
        String id = readString("Appointment ID to complete: ");
        appointmentService.completeAppointment(id);
    }

    
    private static void billingMenu() {
        System.out.println("\n--- Billing ---");
        System.out.println("1. Generate Bill  2. View All Bills  3. View Bill Summary  0. Back");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> generateBill();
            case 2 -> viewAllBills();
            case 3 -> viewBillSummary();
        }
    }

    private static void generateBill() {
        String aid = readString("Appointment ID: ");
        System.out.println("Billing type: 1. Standard  2. Emergency  3. Insurance");
        int bt = readInt("Choice: ");
        BillingStrategy strategy = switch (bt) {
            case 2 -> BillingStrategy.emergency();
            case 3 -> { double cov = readDouble("Insurance coverage % (0-1): ");
                        yield BillingStrategy.insurance(cov); }
            default -> BillingStrategy.standard();
        };

        try {
            Appointment appt = appointmentService.getAppointment(aid);
            Optional<Doctor>  doc = doctorService.findById(appt.getDoctorId());
            Optional<Patient> pat = patientService.findById(appt.getPatientId());
            if (doc.isEmpty() || pat.isEmpty()) { System.out.println("Doctor/Patient not found."); return; }
            Bill bill = appointmentService.generateBill(appt, doc.get(), pat.get(), strategy);
            System.out.println(bill.getDisplayInfo());
        } catch (AppointmentNotFoundException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void viewAllBills() {
        List<Bill> bills = appointmentService.getAllBills();
        if (bills.isEmpty()) { System.out.println("No bills."); return; }
        bills.forEach(b -> System.out.println(b.getDisplayInfo()));
    }

    private static void viewBillSummary() {
        String bid = readString("Bill ID: ");
        try {
            BillSummary summary = appointmentService.getSummary(bid);
            System.out.println(summary);
        } catch (AppointmentNotFoundException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

   
    private static void searchMenu() {
        System.out.println("\n--- Search ---");
        System.out.println("1. Search Doctors  2. Search Patients by Name  3. Search Patients by Age");
        int c = readInt("Choice: ");
        switch (c) {
            case 1 -> { String q = readString("Search query: ");
                        doctorService.search(q).forEach(d -> System.out.println(d.getDisplayInfo())); }
            case 2 -> { String n = readString("Patient name: ");
                        patientService.searchPatient(n).forEach(p -> System.out.println(p.getDisplayInfo())); }
            case 3 -> { int age = readInt("Age: ");
                        patientService.searchPatient(age).forEach(p -> System.out.println(p.getDisplayInfo())); }
        }
    }

   

    private static void analyticsMenu() {
        System.out.println("\n--- Analytics (Java 8 Streams) ---");
        System.out.printf("Total Doctors  : %d%n", doctorService.count());
        System.out.printf("Total Patients : %d%n", patientService.count());
        System.out.printf("Total Appts    : %d%n", appointmentService.appointmentCount());
        System.out.printf("Average Fee    : ₹%.2f%n", doctorService.averageFee());
        System.out.printf("Average Pt Age : %.1f%n", patientService.averageAge());
        System.out.printf("Total Revenue  : ₹%.2f%n", appointmentService.totalRevenue());
        System.out.println("\nAppointments per Doctor:");
        appointmentService.appointmentsPerDoctor()
                .forEach((did, cnt) -> doctorService.findById(did).ifPresent(
                        d -> System.out.printf("  Dr. %-20s : %d appts%n", d.getName(), cnt)));
        System.out.println("\nDoctors per Specialization:");
        doctorService.getDoctorCountBySpecialization()
                .forEach((spec, cnt) -> System.out.printf("  %-25s : %d%n", spec.getDisplayName(), cnt));
    }

    
    private static void aiMenu() {
        System.out.println("\n--- AI Doctor Recommendation ---");
        String symptoms = readString("Describe your symptoms: ");
        List<Doctor> recommended = AIHelper.recommendDoctors(symptoms, doctorService.getAvailableDoctors());
        if (recommended.isEmpty()) {
            System.out.println("No matching doctors. Showing all available doctors.");
            doctorService.getAvailableDoctors().forEach(d -> System.out.println(d.getDisplayInfo()));
        } else {
            System.out.println("Recommended Doctors:");
            recommended.forEach(d -> System.out.println(d.getDisplayInfo()));
        }
        System.out.println("\nSuggested appointment slots:");
        AIHelper.suggestSlots().stream().limit(8).forEach(s -> System.out.println("  " + s));
    }

    

    private static void saveData() {
        try {
            CSVUtil.writeDoctors(doctorService.getAllDoctors());
            CSVUtil.writePatients(patientService.getAllPatients());
            CSVUtil.writeAppointments(appointmentService.getAllAppointments());
            System.out.println("Data saved to " + Constants.DATA_DIR);
        } catch (IOException e) {
            System.out.println("[ERROR] Save failed: " + e.getMessage());
        }
    }

    private static void loadData() {
        try {
            doctorService.loadAll(CSVUtil.readDoctors());
            patientService.loadAll(CSVUtil.readPatients());
            appointmentService.loadAppointments(CSVUtil.readAppointments());
            System.out.println("Data loaded from CSV files.");
        } catch (IOException e) {
            System.out.println("[WARN] Could not load data: " + e.getMessage());
            System.out.println("Seeding demo data instead.");
            seedDemoData();
        }
    }

   

    private static void demoAdvancedOOP() {
        System.out.println("\n====== Advanced OOP Demo ======");

        // Deep vs Shallow Copy
        System.out.println("\n[1] Deep vs Shallow Copy (Patient.clone())");
        List<Patient> patients = patientService.getAllPatients();
        if (!patients.isEmpty()) {
            Patient original = patients.get(0);
            original.addAllergy("Penicillin");
            Patient clone = original.clone();
            clone.addAllergy("Sulfa"); // should NOT affect original
            System.out.println("Original allergies: " + original.getAllergies());
            System.out.println("Clone allergies   : " + clone.getAllergies());
            System.out.println("Same object? " + (original == clone));
        } else {
            System.out.println("No patients in system yet.");
        }

       
        System.out.println("\n[2] Immutable BillSummary");
        BillSummary bs = new BillSummary("BILL-DEMO", "Demo Patient",
                500.0, 90.0, 25.0, 565.0, DateUtil.today(), false);
        System.out.println(bs);
        System.out.println("Fields are final — no setters available (compile-time guarantee).");

        
        System.out.println("\n[3] Enums — Specialization & AppointmentStatus");
        System.out.println("Specializations: " + Arrays.toString(Specialization.values()));
        System.out.println("Appointment Statuses: " + Arrays.toString(AppointmentStatus.values()));

        
        System.out.println("\n[4] Singleton — IdGenerator");
        IdGenerator ig1 = IdGenerator.getInstance();
        IdGenerator ig2 = IdGenerator.getInstance();
        System.out.println("Same instance? " + (ig1 == ig2));
        System.out.println("Next IDs: " + ig1.nextPatientId() + ", " + ig1.nextDoctorId());

        
        System.out.println("\n[5] Static blocks — see startup output above (Constants, IdGenerator).");

        
        System.out.println("\n[6] Strategy Pattern — Billing");
        System.out.printf("Standard  base=500: ₹%.2f%n", BillingStrategy.standard().calculateBase(500));
        System.out.printf("Emergency base=500: ₹%.2f%n", BillingStrategy.emergency().calculateBase(500));
        System.out.printf("Insurance 40%% base=500: ₹%.2f%n", BillingStrategy.insurance(0.40).calculateBase(500));

        
        System.out.println("\n[7] Observer — console notifications are live (see *** EVENT *** lines above).");

      
        System.out.println("\n[8] Streams & Lambdas — Top 3 doctors by fee");
        doctorService.getDoctorsSortedByFee().stream()
                .limit(3)
                .forEach(d -> System.out.printf("  Dr. %-20s ₹%.2f%n", d.getName(), d.getConsultationFee()));

        System.out.println("\n====== Demo Complete ======");
    }

    

    private static void seedDemoData() {
        System.out.println("\n[Main] Seeding demo data...");
        try {
            Doctor d1 = doctorService.addDoctor("Dr. Priya Sharma",    42, "F", "9876543210",
                    "priya@meditrack.in", Specialization.CARDIOLOGIST, 1500, "MCI-1001");
            Doctor d2 = doctorService.addDoctor("Dr. Rajan Mehta",     38, "M", "9876543211",
                    "rajan@meditrack.in", Specialization.NEUROLOGIST, 1200, "MCI-1002");
            Doctor d3 = doctorService.addDoctor("Dr. Anita Kulkarni",  35, "F", "9876543212",
                    "anita@meditrack.in", Specialization.DERMATOLOGIST, 800, "MCI-1003");
            Doctor d4 = doctorService.addDoctor("Dr. Suresh Patel",    50, "M", "9876543213",
                    "suresh@meditrack.in", Specialization.ORTHOPEDIC, 1000, "MCI-1004");

            Patient p1 = patientService.addPatient("Sanket Kumbhare",  28, "M", "9123456780",
                    "sanket@email.com", "B+", "None");
            Patient p2 = patientService.addPatient("Meena Joshi",      62, "F", "9123456781",
                    "meena@email.com",  "O+", "Hypertension");
            Patient p3 = patientService.addPatient("Arjun Nair",       35, "M", "9123456782",
                    "arjun@email.com",  "A-", "Asthma");

            Appointment a1 = appointmentService.bookAppointment(p1, d1, "2025-07-10", "Chest checkup");
            Appointment a2 = appointmentService.bookAppointment(p2, d2, "2025-07-12", "Headache");
            appointmentService.bookAppointment(p3, d3, "2025-07-15", "Skin rash");

            appointmentService.generateBill(a1, d1, p1, BillingStrategy.standard());
            appointmentService.generateBill(a2, d2, p2, BillingStrategy.standard());

            System.out.println("[Main] Demo data seeded successfully.\n");
        } catch (InvalidDataException e) {
            System.out.println("[ERROR] Seeding failed: " + e.getMessage());
        }
    }

    

    private static void printBanner() {
        System.out.println("""
             MediTrack — Clinic & Appointment Management
             Version 1.0.0 
                """);
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        try {
            int val = Integer.parseInt(scanner.nextLine().trim());
            return val;
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Defaulting to 0.");
            return 0;
        }
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Defaulting to 0.0.");
            return 0.0;
        }
    }
}
