package be.kdg.prog5.hcs.dto;

import be.kdg.prog5.hcs.domain.Prescription;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
    @NotNull(message = "Date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime dateAppointment;
    @NotNull(message = "Location is required")
    private String location;
}
