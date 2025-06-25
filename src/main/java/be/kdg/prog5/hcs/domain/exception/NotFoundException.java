package be.kdg.prog5.hcs.domain.exception;

import java.io.Serial;

/**
 * This exception is thrown when a resource is not found.
 */
@SuppressWarnings("PMD.CommentSize")
public class NotFoundException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor for NotFoundException.
     *
     * @param message the message to be displayed when the exception is thrown
     */
    public NotFoundException(final String message) {
        super(message);
    }

    /**
     * Constructor for NotFoundException with a cause.
     *
     * @param message the message to be displayed
     * @param cause   the throwable cause error
     */
    public NotFoundException(final String message, final Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a NotFoundException for a specific appointment.
     *
     * @param appointmentId the ID of the appointment that was not found
     * @return a new NotFoundException with a message that the appointment with the given ID was not found
     */
    public static NotFoundException forAppointment(final int appointmentId) {
        return new NotFoundException("Appointment with ID %d was not found".formatted(appointmentId)
        );
    }

    /**
     * Creates a NotFoundException for a doctor.
     *
     * @param doctorId the ID of the doctor that was not found
     * @return a new NotFoundException with a message that the doctor with the given ID was not found
     */
    public static NotFoundException forDoctor(final int doctorId) {
        return new NotFoundException("Doctor with ID %d was not found".formatted(doctorId)
        );
    }

    /**
     * Creates a NotFoundException for a doctor by email.
     *
     * @param doctorEmail the email of the doctor that was not found
     * @return a new NotFoundException with a message that the doctor with the given email was not found
     */
    public static NotFoundException forDoctor(final String doctorEmail) {
        return new NotFoundException("Doctor with email %s was not found".formatted(doctorEmail)
        );
    }

    /**
     * Creates a NotFoundException for a patient.
     *
     * @param patientId the ID of the patient that was not found
     * @return a new NotFoundException with a message that the patient with the given ID was not found
     */
    public static NotFoundException forPatient(final int patientId) {
        return new NotFoundException("Patient with ID %d was not found".formatted(patientId)
        );
    }

    /**
     * Creates a NotFoundException for a patient by email.
     *
     * @param patientEmail the email of the patient that was not found
     * @return a new NotFoundException with a message that the patient with the given email was not found
     */
    public static NotFoundException forPatient(final String patientEmail) {
        return new NotFoundException("Patient with email %s was not found".formatted(patientEmail)
        );
    }

    /**
     * Creates a NotFoundException for a prescription.
     *
     * @param prescriptionId the ID of the prescription that was not found
     * @return a new NotFoundException with a message that the prescription with the given ID was not found
     */
    public static NotFoundException forPrescription(final int prescriptionId) {
        return new NotFoundException("Prescription with ID %d was not found".formatted(prescriptionId)
        );
    }

    /**
     * Creates a NotFoundException for a prescription type.
     *
     * @param prescriptionType the type of the prescription that was not found
     * @param cause the throwable cause error
     * @return a new NotFoundException with a message that the prescription with the given type was not found
     */
    public static NotFoundException forPrescriptionType(final String prescriptionType, final Throwable cause) {
        return new NotFoundException("PrescriptionType %s does not exist.".formatted(prescriptionType), cause);
    }
}
