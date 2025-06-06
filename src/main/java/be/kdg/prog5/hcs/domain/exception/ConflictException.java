package be.kdg.prog5.hcs.domain.exception;

public class ConflictException extends RuntimeException {
    public ConflictException(final String message) {
        super(message);
    }

    public static ConflictException forDoctorEmail(final String email) {
        return new ConflictException("A doctor with email '%s' already exists.".formatted(email));
    }

    public static ConflictException forPatientEmail(final String email) {
        return new ConflictException("A patient with email '%s' already exists.".formatted(email));
    }

    public static ConflictException forUser(final String username) {
        return new ConflictException("A user with username '%s' already exists.".formatted(username));
    }

    public static ConflictException forAppointment() {
        return new ConflictException("An appointment with the same exact data already exists.");
    }

    public static ConflictException forPrescription() {
        return new ConflictException("A prescription with the same exact data already exists.");
    }
}
