package be.kdg.prog5.hcs.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewAppointmentDto {
    @NotNull(message = "Doctor id is required")
    private Integer doctorId;
    @NotNull(message = "Patient id is required")
    private Integer patientId;
    private List<@Positive(message = "Prescription ID must be greater than 0") Integer> prescriptionsIds;
    @NotBlank(message = "Date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$", message = "Birth date must be in format yyyy-MM-dd HH:mm:ss")
    private String dateAppointment;
    @NotBlank(message = "Location is required")
    private String location;
}
