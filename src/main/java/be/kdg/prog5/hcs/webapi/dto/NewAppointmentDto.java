package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 *  Appointment DTO for creating a new appointment
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewAppointmentDto {
    @NotNull(message = "Doctor id is required")
    @Positive(message = "Doctor ID must be greater than 0")
    private Integer doctorId;
    @NotNull(message = "Patient id is required")
    @Positive(message = "Patient ID must be greater than 0")
    private Integer patientId;
    @NotBlank(message = "Date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$", message = "Birth date must be in format yyyy-MM-dd HH:mm:ss")
    private String dateAppointment;
    private String location;
}
