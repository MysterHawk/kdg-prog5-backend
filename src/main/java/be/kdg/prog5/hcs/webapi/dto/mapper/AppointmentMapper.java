package be.kdg.prog5.hcs.webapi.dto.mapper;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.NewAppointmentDto;
import be.kdg.prog5.hcs.service.DoctorService;
import be.kdg.prog5.hcs.service.PatientService;
import be.kdg.prog5.hcs.service.PrescriptionService;
import org.mapstruct.*;

import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, uses = {DoctorMapper.class, PatientMapper.class, PrescriptionMapper.class})
public interface AppointmentMapper {
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    AppointmentDto toAppointmentDto(Appointment appointment);

    @Mapping(source = "doctorId", target = "doctor", qualifiedByName = "doctorIdToDoctor")
    @Mapping(source = "patientId", target = "patient", qualifiedByName = "patientIdToPatient")
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(target = "id", ignore = true)
    @Mapping(source = "prescriptionsIds", target = "prescriptions", qualifiedByName = "prescriptionsIdsToPrescriptions")
    Appointment newDtoToAppointment(NewAppointmentDto dto,
                                     @Context DoctorService doctorService,
                                    @Context PatientService patientService,
                                    @Context PrescriptionService prescriptionService,
                                    @Context UserRole role);

    @Mapping(source = "doctorId", target = "doctor", qualifiedByName = "doctorIdToDoctor")
    @Mapping(source = "patientId", target = "patient", qualifiedByName = "patientIdToPatient")
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(source = "prescriptionsIds", target = "prescriptions", qualifiedByName = "prescriptionsIdsToPrescriptions")
    @Mapping(target = "id", ignore = true)
    Appointment patchDtoToAppointment(PatchAppointmentDto patchAppointmentDto,
                                      @Context DoctorService doctorService,
                                      @Context PatientService patientService,
                                      @Context PrescriptionService prescriptionService,
                                      @Context UserRole role);

    @AfterMapping
    default void linkPrescriptions(@MappingTarget Appointment appointment) {
        if (appointment.getPrescriptions() != null) {
            for (Prescription p : appointment.getPrescriptions()) {
                p.setAppointment(appointment);
            }
        }
    }

    @Named("patientIdToPatient")
    default Patient mapPatient(Integer id, @Context PatientService patientService, @Context UserRole role) {
        return id == null ? null : patientService.getPatientById(id, role);
    }

    @Named("doctorIdToDoctor")
    default Doctor mapDoctor(Integer id, @Context DoctorService doctorService, @Context UserRole role) {
        return id == null ? null : doctorService.getDoctorById(id, role);
    }

    @Named("prescriptionsIdsToPrescriptions")
    default List<Prescription> mapPrescriptions(List<Integer> ids,
                                                @Context PrescriptionService prescriptionService,
                                                @Context UserRole role) {
        return ids == null ? null : prescriptionService.mapPrescriptionIds(ids, role);
    }
}
