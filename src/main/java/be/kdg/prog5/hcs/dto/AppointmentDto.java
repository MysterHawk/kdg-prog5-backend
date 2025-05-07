package be.kdg.prog5.hcs.dto;

import be.kdg.prog5.hcs.domain.Prescription;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentDto {
    private int id;
    @NotNull(message = "Doctor is required")
    private DoctorDto doctor;
    @NotNull(message = "Patient is required")
    private PatientDto patient;
    @NotEmpty(message = "Prescriptions are required")
    private List<Prescription> prescriptions;
    @NotBlank(message = "Date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$", message = "Birth date must be in format yyyy-MM-dd HH:mm:ss")
    private String dateAppointment;
    @NotBlank(message = "Location is required")
    private String location;
}
