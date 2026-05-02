package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import java.util.concurrent.atomic.AtomicInteger;


public class IdGenerator {

    
    private static final IdGenerator INSTANCE = new IdGenerator();

    private final AtomicInteger patientCounter     = new AtomicInteger(1000);
    private final AtomicInteger doctorCounter      = new AtomicInteger(2000);
    private final AtomicInteger appointmentCounter = new AtomicInteger(3000);
    private final AtomicInteger billCounter        = new AtomicInteger(4000);

   
    static {
        System.out.println("[IdGenerator] Eager singleton initialised.");
    }

    private IdGenerator() {}

    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    public String nextPatientId() {
        return Constants.PATIENT_ID_PREFIX + patientCounter.getAndIncrement();
    }

    public String nextDoctorId() {
        return Constants.DOCTOR_ID_PREFIX + doctorCounter.getAndIncrement();
    }

    public String nextAppointmentId() {
        return Constants.APPOINTMENT_ID_PREFIX + appointmentCounter.getAndIncrement();
    }

    public String nextBillId() {
        return Constants.BILL_ID_PREFIX + billCounter.getAndIncrement();
    }

    
    public static class LazyIdGenerator {
        private static final LazyIdGenerator INSTANCE;
        static {
            INSTANCE = new LazyIdGenerator();
            System.out.println("[LazyIdGenerator] Lazy singleton initialised on first use.");
        }

        private final AtomicInteger customCounter = new AtomicInteger(9000);

        private LazyIdGenerator() {}

        public static LazyIdGenerator getInstance() {
            return INSTANCE;
        }

        public String nextCustomId(String prefix) {
            return prefix + customCounter.getAndIncrement();
        }
    }
}
