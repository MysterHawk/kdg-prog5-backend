package be.kdg.prog5.hcs.domain.enums;

import java.util.Random;

public enum PrescriptionType {
    MEDICATION,   // For prescribed medicines
    THERAPY,      // For therapy-related prescriptions (e.g., physical therapy, counseling)
    DIET,         // For dietary prescriptions or recommendations
    LAB_TEST,     // For lab tests or diagnostics
    REFILL,       // For refilling an existing prescription
    MEDICAL_LEAVE, // For sick leave or medical leave recommendations,
    OTHER;         // For other types of prescriptions not covered above

    private static final PrescriptionType[] VALUES = values();
    private static final Random RANDOM = new Random();

    public static PrescriptionType getRandom() {
        return VALUES[RANDOM.nextInt(VALUES.length)];
    }
}
