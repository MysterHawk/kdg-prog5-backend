package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


/**
 * DTO for patients creating appointments (they select doctors)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class PatientNewAppointmentDto extends BaseAppointmentDto {
    /**
     * Unique identifier for the doctor.
     */
    @NotNull(message = "Doctor id is required")
    @Positive(message = "Doctor ID must be greater than 0")
    private Integer doctorId;
}