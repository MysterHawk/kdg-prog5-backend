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

/**
 *  Mapper for Appointment dto
 */
@Mapper(componentModel = SPRING, uses = {DoctorMapper.class, PatientMapper.class, PrescriptionMapper.class})
public interface AppointmentMapper {
    /**
     * @param appointment appointment to map
     * @return appointmentDto
     */
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    AppointmentDto toAppointmentDto(Appointment appointment);

    /**
     * @param dto appointmentDto to map
     * @param doctorService doctorService to get doctor
     * @param patientService patientService to get patient
     * @param role role of the user
     * @return appointment
     */
    @Mapping(source = "doctorId", target = "doctor", qualifiedByName = "doctorIdToDoctor")
    @Mapping(source = "patientId", target = "patient", qualifiedByName = "patientIdToPatient")
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "prescriptions", ignore = true)
    Appointment newDtoToAppointment(NewAppointmentDto dto,
                                     @Context DoctorService doctorService,
                                    @Context PatientService patientService,
                                    @Context UserRole role);

    /**
     * @param patchAppointmentDto appointmentDto to map
     * @param doctorService doctorService to get doctor
     * @param patientService patientService to get patient
     * @param role role of the user
     * @return appointment
     */
    @Mapping(source = "doctorId", target = "doctor", qualifiedByName = "doctorIdToDoctor")
    @Mapping(source = "patientId", target = "patient", qualifiedByName = "patientIdToPatient")
    @Mapping(target = "dateAppointment", source = "dateAppointment", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "prescriptions", ignore = true)
    Appointment patchDtoToAppointment(PatchAppointmentDto patchAppointmentDto,
                                      @Context DoctorService doctorService,
                                      @Context PatientService patientService,
                                      @Context UserRole role);

    /**
     * @param id id of the patient
     * @param patientService patientService to get patient
     * @param role role of the user
     * @return patient
     */
    @Named("patientIdToPatient")
    default Patient mapPatient(Integer id, @Context PatientService patientService, @Context UserRole role) {
        return id == null ? null : patientService.getPatientById(id, role);
    }

    /**
     * @param id id of the doctor
     * @param doctorService doctorService to get doctor
     * @param role role of the user
     * @return doctor
     */
    @Named("doctorIdToDoctor")
    default Doctor mapDoctor(Integer id, @Context DoctorService doctorService, @Context UserRole role) {
        return id == null ? null : doctorService.getDoctorById(id, role);
    }
}
