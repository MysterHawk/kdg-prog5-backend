package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatchAppointmentDto {
    @Positive(message = "doctorId must be greater than 0")
    private Integer doctorId;
    @Positive(message = "patientId must be greater than 0")
    private Integer patientId;
    private List<@Positive(message = "Prescription ID must be greater than 0") Integer> prescriptionsIds;
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$", message = "Birth date must be in format yyyy-MM-dd HH:mm:ss")
    private String dateAppointment;
    @Pattern(regexp = "^\\s*\\S.*$", message = "Gender must not be blank")
    private String location;
}
