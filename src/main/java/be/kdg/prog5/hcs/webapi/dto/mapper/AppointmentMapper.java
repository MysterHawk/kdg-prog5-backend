package be.kdg.prog5.hcs.webapi.dto.mapper;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.NewAppointmentDto;
import be.kdg.prog5.hcs.service.DoctorService;
import be.kdg.prog5.hcs.service.PatientService;
import be.kdg.prog5.hcs.service.PrescriptionService;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, uses = {DoctorMapper.class, PatientMapper.class, PrescriptionMapper.class, DoctorService.class, PatientService.class, PrescriptionService.class})
public interface AppointmentMapper {
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    AppointmentDto toAppointmentDto(Appointment appointment);

    @Mapping(source = "doctorId", target = "doctor", qualifiedByName = "doctorIdToDoctor")
    @Mapping(source = "patientId", target = "patient", qualifiedByName = "patientIdToPatient")
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(target = "id", ignore = true)
    @Mapping(source = "prescriptionsIds", target = "prescriptions", qualifiedByName = "prescriptionsIdsToPrescriptions")
    Appointment newDtoToAppointment(NewAppointmentDto dto);

    @Mapping(source = "doctorId", target = "doctor", qualifiedByName = "doctorIdToDoctor")
    @Mapping(source = "patientId", target = "patient", qualifiedByName = "patientIdToPatient")
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(source = "prescriptionsIds", target = "prescriptions", qualifiedByName = "prescriptionsIdsToPrescriptions")
    @Mapping(target = "id", ignore = true)
    Appointment patchDtoToAppointment(PatchAppointmentDto patchAppointmentDto);

    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    Appointment dtoToAppointment(AppointmentDto appointmentDto);

    @AfterMapping
    default void linkPrescriptions(@MappingTarget Appointment appointment) {
        if (appointment.getPrescriptions() != null) {
            for (Prescription p : appointment.getPrescriptions()) {
                p.setAppointment(appointment);
            }
        }
    }
}
