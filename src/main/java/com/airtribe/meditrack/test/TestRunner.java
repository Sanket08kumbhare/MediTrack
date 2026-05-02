package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.*;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.service.AppointmentService.BillingStrategy;
import com.airtribe.meditrack.util.*;

import java.util.List;
import java.util.Optional;


public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   MediTrack Manual Test Runner");
        System.out.println("========================================\n");

        testValidator();
        testIdGenerator();
        testDoctorService();
        testPatientService();
        testDeepCopy();
        testImmutableBillSummary();
        testEnums();
        testAppointmentService();
        testBillingStrategies();
        testPayableInterface();
        testStreamsAnalytics();
        testDataStore();
        testAIHelper();

        System.out.println("\n========================================");
        System.out.printf("  Results: %d PASSED  |  %d FAILED%n", passed, failed);
        System.out.println("========================================");
    }

    

    private static void testValidator() {
        section("Validator");
        
        assertThrows("requireNonBlank null",
                () -> Validator.requireNonBlank(null, "Field"), InvalidDataException.class);
        assertThrows("requireNonBlank blank",
                () -> Validator.requireNonBlank("   ", "Field"), InvalidDataException.class);
        assertNoThrow("requireNonBlank valid",
                () -> Validator.requireNonBlank("hello", "Field"));
     
        assertThrows("validatePhone short",
                () -> Validator.validatePhone("12345"), InvalidDataException.class);
        assertNoThrow("validatePhone valid",
                () -> Validator.validatePhone("9876543210"));
        
        assertThrows("validateEmail bad",
                () -> Validator.validateEmail("notAnEmail"), InvalidDataException.class);
        assertNoThrow("validateEmail valid",
                () -> Validator.validateEmail("test@example.com"));
    }

    private static void testIdGenerator() {
        section("IdGenerator (Singleton)");
        IdGenerator ig1 = IdGenerator.getInstance();
        IdGenerator ig2 = IdGenerator.getInstance();
        assertEquals("Singleton same instance", ig1, ig2);
        String pid = ig1.nextPatientId();
        assertTrue("Patient ID starts with PAT-", pid.startsWith("PAT-"));
        assertTrue("Doctor ID starts with DOC-", ig1.nextDoctorId().startsWith("DOC-"));
        assertTrue("Appt ID starts with APT-", ig1.nextAppointmentId().startsWith("APT-"));
    }

    private static void testDoctorService() {
        section("DoctorService — CRUD & Search");
        DoctorService svc = new DoctorService();
        try {
            Doctor d = svc.addDoctor("Dr. Test", 40, "M", "9000000001",
                    "test@doc.com", Specialization.CARDIOLOGIST, 1500, "LIC-001");
            assertNotNull("Doctor created", d);
            assertEquals("Doctor in store", 1, svc.count());

            
            Optional<Doctor> found = svc.findById(d.getId());
            assertTrue("findById returns doctor", found.isPresent());

            
            List<Doctor> byName = svc.searchDoctor("Test");
            assertTrue("searchDoctor by name", !byName.isEmpty());
            List<Doctor> bySpec = svc.searchDoctor(Specialization.CARDIOLOGIST);
            assertTrue("searchDoctor by specialization", !bySpec.isEmpty());
            List<Doctor> byFee  = svc.searchDoctor(2000.0);
            assertTrue("searchDoctor by max fee", !byFee.isEmpty());

            
            assertTrue("deleteDoctor", svc.deleteDoctor(d.getId()));
            assertEquals("Store empty after delete", 0, svc.count());

        } catch (InvalidDataException e) {
            fail("DoctorService CRUD threw: " + e.getMessage());
        }
    }

    private static void testPatientService() {
        section("PatientService — CRUD & Search");
        PatientService svc = new PatientService();
        try {
            Patient p = svc.addPatient("Test Patient", 30, "F", "9000000002",
                    "tp@email.com", "A+", "None");
            assertNotNull("Patient created", p);
            assertEquals("Patient in store", 1, svc.count());

            
            assertFalse("searchPatient by name", svc.searchPatient("Test Patient").isEmpty());
            assertEquals("searchPatient by age", 1, svc.searchPatient(30).size());
            assertTrue("searchPatient by id exact", svc.searchPatient(p.getId(), true).isPresent());

        } catch (InvalidDataException e) {
            fail("PatientService threw: " + e.getMessage());
        }
    }

    private static void testDeepCopy() {
        section("Deep vs Shallow Copy (Patient.clone())");
        try {
            PatientService svc = new PatientService();
            Patient orig = svc.addPatient("Clone Test", 25, "M", "9000000003",
                    "clone@email.com", "O-", "None");
            orig.addAllergy("Penicillin");

            Patient clone = orig.clone();
            clone.addAllergy("Aspirin");  // should NOT appear in original

            assertTrue("Original has Penicillin", orig.getAllergies().contains("Penicillin"));
            assertFalse("Original does NOT have Aspirin", orig.getAllergies().contains("Aspirin"));
            assertTrue("Clone has both allergies", clone.getAllergies().contains("Aspirin"));
            assertFalse("Different references", orig == clone);
        } catch (InvalidDataException e) {
            fail("Deep copy test threw: " + e.getMessage());
        }
    }

    private static void testImmutableBillSummary() {
        section("Immutable BillSummary");
        BillSummary bs = new BillSummary("B1", "Patient X", 500, 90, 25, 565,
                DateUtil.today(), false);
        assertEquals("BillId correct", "B1", bs.getBillId());
        assertEquals("Total correct", 565.0, bs.getTotalAmount());
        
        assertNotNull("BillSummary not null", bs);
    }

    private static void testEnums() {
        section("Enums");
        assertEquals("Specialization display", "Cardiologist",
                Specialization.CARDIOLOGIST.getDisplayName());
        Specialization s = Specialization.fromString("CARDIOLOGIST");
        assertEquals("Specialization.fromString", Specialization.CARDIOLOGIST, s);
        assertNull("fromString invalid returns null", Specialization.fromString("NONEXISTENT"));

        assertEquals("AppointmentStatus display", "Confirmed",
                AppointmentStatus.CONFIRMED.getDisplayName());
        assertEquals("AppointmentStatus fromString", AppointmentStatus.CANCELLED,
                AppointmentStatus.fromString("CANCELLED"));
    }

    private static void testAppointmentService() {
        section("AppointmentService");
        DoctorService  ds = new DoctorService();
        PatientService ps = new PatientService();
        AppointmentService as = new AppointmentService();
        try {
            Doctor  d = ds.addDoctor("Dr. Appt", 45, "M", "9000000004",
                    "appt@doc.com", Specialization.GENERAL_PHYSICIAN, 800, "LIC-X");
            Patient p = ps.addPatient("Appt Pat", 29, "F", "9000000005",
                    "ap@em.com", "B-", "None");

            Appointment a = as.bookAppointment(p, d, "2025-08-01", "Routine checkup");
            assertEquals("Status CONFIRMED", AppointmentStatus.CONFIRMED, a.getStatus());

           
            as.cancelAppointment(a.getId());
            Appointment cancelled = as.getAppointment(a.getId());
            assertEquals("Status CANCELLED", AppointmentStatus.CANCELLED, cancelled.getStatus());

            
            assertThrows("getAppointment not found",
                    () -> as.getAppointment("NONEXISTENT"), AppointmentNotFoundException.class);

        } catch (Exception e) {
            fail("AppointmentService test threw: " + e.getMessage());
        }
    }

    private static void testBillingStrategies() {
        section("Billing Strategies (Strategy Pattern)");
        assertEquals("Standard base", 500.0, BillingStrategy.standard().calculateBase(500));
        assertEquals("Emergency 1.5x", 750.0, BillingStrategy.emergency().calculateBase(500));
        assertEquals("Insurance 40%", 300.0, BillingStrategy.insurance(0.40).calculateBase(500));
    }

    private static void testPayableInterface() {
        section("Payable Interface");
        try {
            Patient senior = new Patient("P-S", "Senior", 65, "F", "9000000006",
                    "s@em.com", "O+", "None");
            senior.validate();
           
            double payment = senior.calculatePayment(1000);
            assertTrue("Senior payment < 1180 (no discount would be 1180)",
                    payment < 1180.0);
            assertFalse("Senior has no pending dues initially", senior.hasPendingDues());
            senior.addToBalance(500);
            assertTrue("Senior has dues after balance add", senior.hasPendingDues());
        } catch (InvalidDataException e) {
            fail("Payable test threw: " + e.getMessage());
        }
    }

    private static void testStreamsAnalytics() {
        section("Streams & Lambdas — DoctorService analytics");
        DoctorService svc = new DoctorService();
        try {
            svc.addDoctor("Dr. Stream1", 40, "M", "9000000007",
                    "s1@d.com", Specialization.CARDIOLOGIST, 1200, "L1");
            svc.addDoctor("Dr. Stream2", 35, "F", "9000000008",
                    "s2@d.com", Specialization.CARDIOLOGIST, 1800, "L2");
            svc.addDoctor("Dr. Stream3", 50, "M", "9000000009",
                    "s3@d.com", Specialization.DERMATOLOGIST, 900, "L3");

            double avg = svc.averageFee();
            assertTrue("Average fee > 0", avg > 0);
            assertEquals("Filter by CARDIOLOGIST", 2,
                    svc.filterBySpecialization(Specialization.CARDIOLOGIST).size());

            List<Doctor> sorted = svc.getDoctorsSortedByFee();
            assertTrue("Sorted ascending", sorted.get(0).getConsultationFee()
                    <= sorted.get(sorted.size() - 1).getConsultationFee());

        } catch (InvalidDataException e) {
            fail("Streams test threw: " + e.getMessage());
        }
    }

    private static void testDataStore() {
        section("DataStore<T> generic class");
        DataStore<Doctor> store = new DataStore<>(Doctor::getId);
        try {
            Doctor d = new Doctor("D-T1", "Test", 40, "M", "9000000010",
                    "t@d.com", Specialization.GENERAL_PHYSICIAN, 500, "LX");
            store.save(d);
            assertEquals("Count 1", 1, store.count());
            assertTrue("findById exists", store.findById("D-T1").isPresent());
            assertTrue("exists()", store.exists("D-T1"));
            assertFalse("not exists", store.exists("NONE"));
            store.deleteById("D-T1");
            assertEquals("Count 0 after delete", 0, store.count());
        } catch (Exception e) {
            fail("DataStore test threw: " + e.getMessage());
        }
    }

    private static void testAIHelper() {
        section("AIHelper — Rule-based Recommendations");
        assertEquals("Heart → Cardiologist", Specialization.CARDIOLOGIST,
                AIHelper.recommendSpecialization("I have chest pain and heart palpitations"));
        assertEquals("Rash → Dermatologist", Specialization.DERMATOLOGIST,
                AIHelper.recommendSpecialization("I have a skin rash"));
        assertEquals("Unknown → General", Specialization.GENERAL_PHYSICIAN,
                AIHelper.recommendSpecialization("I feel tired"));
        List<String> slots = AIHelper.suggestSlots();
        assertFalse("Slots not empty", slots.isEmpty());
    }

    

    private static void section(String name) {
        System.out.println("\n--- " + name + " ---");
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) pass(name); else fail(name + " [expected true]");
    }

    private static void assertFalse(String name, boolean condition) {
        if (!condition) pass(name); else fail(name + " [expected false]");
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        if (expected == null ? actual == null : expected.equals(actual)) pass(name);
        else fail(name + " [expected=" + expected + ", actual=" + actual + "]");
    }

    private static void assertEquals(String name, double expected, double actual) {
        if (Math.abs(expected - actual) < 0.001) pass(name);
        else fail(name + " [expected=" + expected + ", actual=" + actual + "]");
    }

    private static void assertEquals(String name, int expected, int actual) {
        if (expected == actual) pass(name);
        else fail(name + " [expected=" + expected + ", actual=" + actual + "]");
    }

    private static void assertNotNull(String name, Object obj) {
        if (obj != null) pass(name); else fail(name + " [expected non-null]");
    }

    private static void assertNull(String name, Object obj) {
        if (obj == null) pass(name); else fail(name + " [expected null, got " + obj + "]");
    }

    @FunctionalInterface
    interface ThrowingRunnable { void run() throws Exception; }

    private static void assertThrows(String name, ThrowingRunnable action, Class<? extends Exception> exClass) {
        try {
            action.run();
            fail(name + " [expected " + exClass.getSimpleName() + " but none thrown]");
        } catch (Exception e) {
            if (exClass.isInstance(e)) pass(name);
            else fail(name + " [expected " + exClass.getSimpleName() + ", got " + e.getClass().getSimpleName() + "]");
        }
    }

    private static void assertNoThrow(String name, ThrowingRunnable action) {
        try { action.run(); pass(name); }
        catch (Exception e) { fail(name + " [unexpected: " + e.getMessage() + "]"); }
    }

    private static void pass(String name) {
        System.out.println("  ✔ PASS : " + name);
        passed++;
    }

    private static void fail(String name) {
        System.out.println("  ✘ FAIL : " + name);
        failed++;
    }
}
