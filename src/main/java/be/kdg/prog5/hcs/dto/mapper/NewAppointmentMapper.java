package be.kdg.prog5.hcs.dto.mapper;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.dto.NewAppointmentDto;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.service.DoctorService;
import be.kdg.prog5.hcs.service.PatientService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper(componentModel = "spring", uses = {DoctorService.class, PatientService.class})
public interface NewAppointmentMapper {

    @Mapping(source = "doctorId", target = "doctor", qualifiedByName = "doctorIdToDoctor")
    @Mapping(source = "patientId", target = "patient", qualifiedByName = "patientIdToPatient")
    @Mapping(source = "dateAppointment", target = "dateAppointment", qualifiedByName = "stringToLocalDateTime")
    Appointment toEntity(NewAppointmentDto dto);

    @Named("stringToLocalDateTime")
    static LocalDateTime stringToLocalDateTime(String dateString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.parse(dateString, formatter);
    }
}