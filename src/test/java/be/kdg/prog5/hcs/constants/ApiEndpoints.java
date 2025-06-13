package be.kdg.prog5.hcs.constants;

/**
 * This class contains constants for Api endpoints used in the application.
 */
@SuppressWarnings({"PMD.DataClass", "PMD.LongVariable"})
public final class ApiEndpoints {
    /**
     * Base endpoint for patients' page
     */
    public static final String PATIENTS_BASE = "/patients";
    /**
     * Base endpoint for the patient's details page
     */
    public static final String PATIENT_BY_ID = "/patients/{id}";
    /**
     * Base api endpoint for searching appointments
     */
    public static final String API_SEARCH_APPOINTMENTS = "/api/appointments?searchTerm={searchTerm}";
    /**
     * Base api endpoint for fetching a specific appointment by ID
     */
    public static final String API_APPOINTMENT_BY_ID = "/api/appointments/{id}";
    /**
     * Base api endpoint for fetching a specific prescription by ID
     */
    public static final String API_PRESCRIPTION_BY_ID = "/api/prescriptions/{id}";
    /**
     * Base api endpoint for fetching a specific patient by ID
     */
    public static final String API_PATIENT_BY_ID = "/api/patients/{id}";
    /**
     * Base api endpoint for fetching a specific doctor by ID
     */
    public static final String API_DOCTOR_BY_ID = "/api/doctors/{id}";

    private ApiEndpoints() {
        // Prevent instantiation
    }
}
