package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Appointment DTO for creating a new appointment.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewAppointmentDto {
    /**
     * Unique identifier for the doctor.
     */
    @NotNull(message = "Doctor id is required")
    @Positive(message = "Doctor ID must be greater than 0")
    private Integer doctorId;
    /**
     * Unique identifier for the patient.
     */
    @NotNull(message = "Patient id is required")
    @Positive(message = "Patient ID must be greater than 0")
    private Integer patientId;
    /**
     * Date and time of the appointment in the format yyyy-MM-dd HH:mm:ss.
     */
    @NotBlank(message = "Date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$", message = "Birth date must be in format yyyy-MM-dd HH:mm:ss")
    private String dateAppointment;
    /**
     * Location of the appointment.
     */
    private String location;
}
