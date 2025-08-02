package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new appointment for a doctor.
 * Extends BaseAppointmentDto to include common appointment fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class DoctorNewAppointmentDto extends BaseAppointmentDto {
    /**
     * Unique identifier for the patient.
     */
    @NotNull(message = "Patient id is required")
    @Positive(message = "Patient ID must be greater than 0")
    private Integer patientId;
}
