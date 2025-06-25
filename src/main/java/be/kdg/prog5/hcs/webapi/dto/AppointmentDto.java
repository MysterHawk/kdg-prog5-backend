package be.kdg.prog5.hcs.webapi.dto;

import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Appointment DTO to represent the appointment data during the responses.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentDto {
    /**
     * Unique identifier for the appointment.
     */
    @SuppressWarnings("PMD.ShortVariable")
    private Integer id;
    /**
     * Doctor associated with the appointment.
     */
    @NotNull(message = "Doctor is required")
    private DoctorDto doctor;
    /**
     * Patient associated with the appointment.
     */
    @NotNull(message = "Patient is required")
    private PatientDto patient;
    /**
     * List of prescriptions associated with the appointment.
     */
    @NotEmpty(message = "Prescriptions are required")
    private List<PrescriptionDto> prescriptions;
    /**
     * Date and time of the appointment in the format yyyy-MM-dd HH:mm:ss.
     */
    @NotBlank(message = "Date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$", message = "Birth date must be in format yyyy-MM-dd HH:mm:ss")
    private String dateAppointment;
    /**
     * Location of the appointment.
     */
    @NotBlank(message = "Location is required")
    private String location;
}
