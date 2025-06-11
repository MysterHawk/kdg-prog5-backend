package be.kdg.prog5.hcs.constants;

/**
 * Contains constant values used across Appointment test classes for consistent and centralized test data configuration.
 *
 * <p>This class is intended to be used in unit and integration tests involving appointments,
 * doctors, patients, and locations.</p>
 */
public class AppointmentTestConstants {

    /**
     * Total number of appointments created for testing.
     */
    public static final int TOTAL_APPOINTMENTS = 6;

    /**
     * Total number of distinct patients in the test dataset.
     */
    public static final int TOTAL_PATIENTS = 3;

    /**
     * Total number of distinct doctors in the test dataset.
     */
    public static final int TOTAL_DOCTORS = 4;

    /**
     * Number of appointments assigned to each doctor.
     */
    public static final int APPOINTMENTS_PER_DOCTOR = 2;

    /**
     * Number of appointments for the first patient in the test dataset.
     */
    public static final int APPOINTMENTS_FIRST_PATIENT = 3;

    /**
     * Number of appointments for the second patient in the test dataset.
     */
    public static final int APPOINTMENTS_SECOND_PATIENT = 2;

    /**
     * Number of appointments for the third patient in the test dataset.
     */
    public static final int APPOINTMENTS_THIRD_PATIENT = 1;

    /**
     * Number of appointments assigned per location in the test dataset.
     */
    public static final int APPOINTMENT_PER_LOCATION = 1;

    /**
     * Represents a single appointment for use in tests that require only one instance.
     */
    public static final int SINGLE_APPOINTMENT = 1;
}
