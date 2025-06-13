package be.kdg.prog5.hcs.constants;

/**
 * Constants for numbers of elements in the appointment test dataset.
 */
@SuppressWarnings({"PMD.DataClass", "PMD.LongVariable"})
public final class AppointmentTestConstants {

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
