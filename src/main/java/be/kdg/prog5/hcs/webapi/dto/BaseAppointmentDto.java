package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  Base DTO for appointments in the Health Care System (HCS).
 */
@Data
@NoArgsConstructor
@SuppressWarnings("PMD.AbstractClassWithoutAbstractMethod")
public abstract class BaseAppointmentDto {
    /**
     * Date and time of the appointment in the format yyyy-MM-dd HH:mm:ss.
     */
    @NotBlank(message = "Date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$",
            message = "Date must be in format yyyy-MM-dd HH:mm:ss")
    private String dateAppointment;

    /**
     * Location of the appointment.
     */
    private String location;
}

