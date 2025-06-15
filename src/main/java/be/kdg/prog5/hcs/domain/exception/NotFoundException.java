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
     * @param message the message to be displayed when the exception is thrown
     */
    public NotFoundException(final String message) {
        super(message);
    }

    /**
     * @param message the message to be displayed
     * @param cause   the throwable cause error
     */
    public NotFoundException(final String message, final Throwable cause) {
        super(message, cause);
    }

    /**
     * @param appointmentId the ID of the appointment that was not found
     * @return a new NotFoundException with a message that the appointment with the given ID was not found
     */
    public static NotFoundException forAppointment(final int appointmentId) {
        return new NotFoundException("Appointment with ID %d was not found".formatted(appointmentId)
        );
    }

    /**
     * @param doctorId the ID of the doctor that was not found
     * @return a new NotFoundException with a message that the doctor with the given ID was not found
     */
    public static NotFoundException forDoctor(final int doctorId) {
        return new NotFoundException("Doctor with ID %d was not found".formatted(doctorId)
        );
    }

    /**
     * @param doctorEmail the email of the doctor that was not found
     * @return a new NotFoundException with a message that the doctor with the given email was not found
     */
    public static NotFoundException forDoctor(final String doctorEmail) {
        return new NotFoundException("Doctor with email %s was not found".formatted(doctorEmail)
        );
    }

    /**
     * @param patientId the ID of the patient that was not found
     * @return a new NotFoundException with a message that the patient with the given ID was not found
     */
    public static NotFoundException forPatient(final int patientId) {
        return new NotFoundException("Patient with ID %d was not found".formatted(patientId)
        );
    }

    /**
     * @param patientEmail the email of the patient that was not found
     * @return a new NotFoundException with a message that the patient with the given email was not found
     */
    public static NotFoundException forPatient(final String patientEmail) {
        return new NotFoundException("Patient with email %s was not found".formatted(patientEmail)
        );
    }

    /**
     * @param prescriptionId the ID of the prescription that was not found
     * @return a new NotFoundException with a message that the prescription with the given ID was not found
     */
    public static NotFoundException forPrescription(final int prescriptionId) {
        return new NotFoundException("Prescription with ID %d was not found".formatted(prescriptionId)
        );
    }

    /**
     * @param prescriptionType the type of the prescription that was not found
     * @return a new NotFoundException with a message that the prescription with the given type was not found
     */
    public static NotFoundException forPrescriptionType(final String prescriptionType, final Throwable cause) {
        return new NotFoundException("PrescriptionType %s does not exist.".formatted(prescriptionType), cause);
    }
}
