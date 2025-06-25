package be.kdg.prog5.hcs.domain.enums;

/**
 * Enumeration representing different types of prescriptions.
 */
public enum PrescriptionType {
    /**
     * Represents a prescription for medication.
     */
    MEDICATION,
    /**
     * Represents a prescription for therapy (e.g., physical therapy, counseling).
     */
    THERAPY,
    /**
     * Represents a prescription for dietary recommendations.
     */
    DIET,
    /**
     * Represents a prescription for lab tests or diagnostics.
     */
    LAB_TEST,
    /**
     * Represents a prescription for refilling an existing prescription.
     */
    REFILL,
    /**
     * Represents a prescription for medical leave or sick leave recommendations.
     */
    MEDICAL_LEAVE,
    /**
     * Represents other types of prescriptions not covered above.
     */
    OTHER
}
