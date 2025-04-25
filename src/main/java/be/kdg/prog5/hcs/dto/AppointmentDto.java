package be.kdg.prog5.hcs.dto;

import be.kdg.prog5.hcs.domain.Prescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class AppointmentDto {
    private int id;
    private DoctorDto doctor;
    private PatientDto patient;
    private List<Prescription> prescriptions;
    private LocalDateTime dateAppointment;
    private String location;
}
