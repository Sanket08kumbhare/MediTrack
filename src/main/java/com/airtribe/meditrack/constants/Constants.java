package com.airtribe.meditrack.constants;


public final class Constants {

    private Constants() {}

    
    public static final double TAX_RATE          = 0.18;   // 18% GST
    public static final double DISCOUNT_RATE     = 0.05;   // 5% discount for senior patients
    public static final int    SENIOR_AGE_CUTOFF = 60;

    
    public static final String DATA_DIR              = "data/";
    public static final String PATIENTS_CSV          = DATA_DIR + "patients.csv";
    public static final String DOCTORS_CSV           = DATA_DIR + "doctors.csv";
    public static final String APPOINTMENTS_CSV      = DATA_DIR + "appointments.csv";
    public static final String PATIENTS_SER          = DATA_DIR + "patients.ser";
    public static final String DOCTORS_SER           = DATA_DIR + "doctors.ser";
    public static final String APPOINTMENTS_SER      = DATA_DIR + "appointments.ser";

    
    public static final String PATIENT_ID_PREFIX     = "PAT-";
    public static final String DOCTOR_ID_PREFIX      = "DOC-";
    public static final String APPOINTMENT_ID_PREFIX = "APT-";
    public static final String BILL_ID_PREFIX        = "BILL-";

    
    public static final String DATE_FORMAT           = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT       = "yyyy-MM-dd HH:mm";
    public static final String APP_NAME              = "MediTrack";
    public static final String APP_VERSION           = "1.0.0";

   
    static {
        System.out.println("[Constants] Loaded: TAX_RATE=" + TAX_RATE
                + ", SENIOR_CUTOFF=" + SENIOR_AGE_CUTOFF);
    }
}
