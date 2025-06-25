package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Appointment DTO for patching an appointment.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatchAppointmentDto {
    /**
     * Unique identifier for the appointment.
     */
    @Positive(message = "doctorId must be greater than 0")
    private Integer doctorId;
    /**
     * Unique identifier for the patient.
     */
    @Positive(message = "patientId must be greater than 0")
    private Integer patientId;
    /**
     * Date and time of the appointment in the format yyyy-MM-dd HH:mm:ss.
     */
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$", message = "Birth date must be in format yyyy-MM-dd HH:mm:ss")
    private String dateAppointment;
    /**
     * Location of the appointment.
     */
    @Pattern(regexp = "^\\s*\\S.*$", message = "Gender must not be blank")
    private String location;
}
