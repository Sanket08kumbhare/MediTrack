package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;

import java.util.*;


public final class AIHelper {

    private AIHelper() {}

    
    private static final Map<String, Specialization> SYMPTOM_MAP;

    static {
        Map<String, Specialization> map = new LinkedHashMap<>();
        map.put("heart",       Specialization.CARDIOLOGIST);
        map.put("chest",       Specialization.CARDIOLOGIST);
        map.put("cardiac",     Specialization.CARDIOLOGIST);
        map.put("skin",        Specialization.DERMATOLOGIST);
        map.put("rash",        Specialization.DERMATOLOGIST);
        map.put("acne",        Specialization.DERMATOLOGIST);
        map.put("headache",    Specialization.NEUROLOGIST);
        map.put("migraine",    Specialization.NEUROLOGIST);
        map.put("nerve",       Specialization.NEUROLOGIST);
        map.put("bone",        Specialization.ORTHOPEDIC);
        map.put("joint",       Specialization.ORTHOPEDIC);
        map.put("fracture",    Specialization.ORTHOPEDIC);
        map.put("child",       Specialization.PEDIATRICIAN);
        map.put("infant",      Specialization.PEDIATRICIAN);
        map.put("anxiety",     Specialization.PSYCHIATRIST);
        map.put("depression",  Specialization.PSYCHIATRIST);
        map.put("mental",      Specialization.PSYCHIATRIST);
        map.put("cancer",      Specialization.ONCOLOGIST);
        map.put("tumor",       Specialization.ONCOLOGIST);
        map.put("ear",         Specialization.ENT);
        map.put("throat",      Specialization.ENT);
        map.put("nose",        Specialization.ENT);
        SYMPTOM_MAP = Collections.unmodifiableMap(map);
    }

    
    public static Specialization recommendSpecialization(String symptoms) {
        if (symptoms == null || symptoms.isBlank()) return Specialization.GENERAL_PHYSICIAN;
        String lower = symptoms.toLowerCase();
        for (Map.Entry<String, Specialization> entry : SYMPTOM_MAP.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return Specialization.GENERAL_PHYSICIAN;
    }

    
    public static List<Doctor> recommendDoctors(String symptoms, List<Doctor> doctors) {
        Specialization spec = recommendSpecialization(symptoms);
        System.out.println("[AIHelper] Symptom analysis → recommended: " + spec.getDisplayName());
        List<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.isAvailable() && d.getSpecialization() == spec) {
                result.add(d);
            }
        }
        return result;
    }

    
    public static List<String> suggestSlots() {
        List<String> slots = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        String[] times = {"09:00", "11:00", "14:00", "16:00"};
        for (int i = 1; i <= 7; i++) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
            int dow = cal.get(Calendar.DAY_OF_WEEK);
            if (dow == Calendar.SUNDAY) continue; // no Sunday slots
            String date = String.format("%04d-%02d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH));
            for (String t : times) {
                slots.add(date + " " + t);
            }
        }
        return slots;
    }
}
