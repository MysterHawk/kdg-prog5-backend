package be.kdg.prog5.hcs.domain.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(final String message) {
        super(message);
    }

    public static NotFoundException forAppointment(final int appointmentId) {
        return new NotFoundException("Appointment with ID %d was not found".formatted(appointmentId)
        );
    }
    public static NotFoundException forDoctor(final int doctorId) {
        return new NotFoundException("Doctor with ID %d was not found".formatted(doctorId)
        );
    }

    public static NotFoundException forDoctor(final String doctorEmail) {
        return new NotFoundException("Doctor with email %s was not found".formatted(doctorEmail)
        );
    }

    public static NotFoundException forPatient(final int patientId) {
        return new NotFoundException("Patient with ID %d was not found".formatted(patientId)
        );
    }

    public static NotFoundException forPatient(final String patientEmail) {
        return new NotFoundException("Patient with email %s was not found".formatted(patientEmail)
        );
    }

    public static NotFoundException forPrescription(final int prescriptionId) {
        return new NotFoundException("Prescription with ID %d was not found".formatted(prescriptionId)
        );
    }

    public static NotFoundException forPrescriptionType(final String prescriptionType){
        return new NotFoundException("PrescriptionType %s does not exist.".formatted(prescriptionType)
        );
    }

}
