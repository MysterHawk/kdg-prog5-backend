package be.kdg.prog5.hcs.domain.exception;

import java.io.Serial;

/**
 * This exception is thrown when a conflict occurs during creation of a new entity.
 */
public class ConflictException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new ConflictException with a default message.
     *
     * @param message the message to be displayed
     */
    public ConflictException(final String message) {
        super(message);
    }

    /**
     * Creates a new ConflictException for a doctor with the given email.
     *
     * @param email the email of the doctor
     * @return a new ConflictException
     */
    public static ConflictException forDoctorEmail(final String email) {
        return new ConflictException("A doctor with email '%s' already exists.".formatted(email));
    }

    /**
     * Creates a new ConflictException for a patient with the given email.
     *
     * @param email the email of the patient
     * @return a new ConflictException
     */
    public static ConflictException forPatientEmail(final String email) {
        return new ConflictException("A patient with email '%s' already exists.".formatted(email));
    }

    /**
     * Creates a new ConflictException for a user with the given username.
     *
     * @param username the username of the user
     * @return a new ConflictException
     */
    public static ConflictException forUser(final String username) {
        return new ConflictException("A user with username '%s' already exists.".formatted(username));
    }

    /**
     * Creates a new ConflictException for an appointment with the same exact data.
     *
     * @return a new ConflictException
     */
    public static ConflictException forAppointment() {
        return new ConflictException("An appointment with the same exact data already exists.");
    }

    /**
     * Creates a new ConflictException for a prescription with the same exact data.
     *
     * @return a new ConflictException
     */
    public static ConflictException forPrescription() {
        return new ConflictException("A prescription with the same exact data already exists.");
    }
}
