package be.kdg.prog5.hcs.webapi.dto.mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.service.DoctorService;
import be.kdg.prog5.hcs.service.PatientService;
import be.kdg.prog5.hcs.webapi.dto.AdminNewAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.DoctorNewAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatientNewAppointmentDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Mapper for Appointment dto.
 */
@Mapper(componentModel = SPRING, uses = {DoctorMapper.class, PatientMapper.class, PrescriptionMapper.class})
@SuppressWarnings("PMD.CommentSize")
public interface AppointmentMapper {
    /**
     * * Constant for the dateAppointment field in AppointmentDto.
     */
    String DATE_APPOINTMENT = "dateAppointment";
    /**
     * * Constant for the datetime format used in AppointmentDto and Appointment.
     */
    String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    /**
     * * Constant for the prescription field in AppointmentDto and Appointment.
     */
    String PRESCRIPTIONS = "prescriptions";
    /**
     * * Constant for the doctor field in AppointmentDto and Appointment.
     */
    String DOCTOR = "doctor";
    /**
     * * Constant for the doctorId field in AppointmentDto and Appointment.
     */
    String DOCTOR_ID = "doctorId";
    /**
     * * Constant for the patient field in AppointmentDto and Appointment.
     */
    String PATIENT = "patient";
    /**
     * * Constant for the patientId field in AppointmentDto and Appointment.
     */
    String PATIENT_ID = "patientId";
    /**
     * * Constant for the qualified names used in mappings to convert IDs to entities.
     */
    String DOC_MAPPER_ID = "doctorIdToDoctor";
    /**
     * * Constant for id of the patient mapper method.
     */
    String PAT_MAPPER_ID = "patientIdToPatient";

    /**
     * * Constant for the prefix used in DTO mappings.
     */
    String DTO = "dto.";

    /**
     * @param dto appointmentDto to map
     * @return appointment entity
     */
    @Mapping(target = DOCTOR, source = DOCTOR)
    @Mapping(source = PATIENT, target = PATIENT)
    @Mapping(target = DATE_APPOINTMENT, source = DTO + DATE_APPOINTMENT, dateFormat = DATE_TIME_FORMAT)
    @Mapping(target = PRESCRIPTIONS, source = PRESCRIPTIONS)
    Appointment toAppointment(AppointmentDto dto);

    /**
     * Maps an Appointment to an AppointmentDto.
     *
     * @param appointment appointment to map
     * @return appointmentDto
     */
    @Mapping(target = DATE_APPOINTMENT, source = DATE_APPOINTMENT, dateFormat = DATE_TIME_FORMAT)
    AppointmentDto toAppointmentDto(Appointment appointment);

    /**
     * Maps a DoctorNewAppointmentDto to an Appointment.
     *
     * @param dto            doctorNewAppointmentDto to map
     * @param doctorId       id of the authenticated doctor
     * @param doctorService  doctorService to get doctor
     * @param patientService patientService to get patient
     * @param role           role of the user that is asking for the mapping
     * @return appointment
     */
    @Mapping(target = DOCTOR, source = DOCTOR_ID, qualifiedByName = DOC_MAPPER_ID)
    @Mapping(source = DTO + PATIENT_ID, target = PATIENT, qualifiedByName = PAT_MAPPER_ID)
    @Mapping(target = DATE_APPOINTMENT, source = DTO + DATE_APPOINTMENT, dateFormat = DATE_TIME_FORMAT)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = PRESCRIPTIONS, ignore = true)
    Appointment doctorDtoToAppointment(DoctorNewAppointmentDto dto,
                                       Integer doctorId,
                                       @Context DoctorService doctorService,
                                       @Context PatientService patientService,
                                       @Context UserRole role);

    /**
     * Maps a PatientNewAppointmentDto to an Appointment.
     *
     * @param dto            patientNewAppointmentDto to map
     * @param patientId      id of the authenticated patient
     * @param doctorService  doctorService to get doctor
     * @param patientService patientService to get patient
     * @param role           role of the user that is asking for the mapping
     * @return appointment
     */
    @Mapping(source = DTO + DOCTOR_ID, target = DOCTOR, qualifiedByName = DOC_MAPPER_ID)
    @Mapping(target = PATIENT, source = PATIENT_ID, qualifiedByName = PAT_MAPPER_ID)
    @Mapping(target = DATE_APPOINTMENT, source = DTO + DATE_APPOINTMENT, dateFormat = DATE_TIME_FORMAT)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = PRESCRIPTIONS, ignore = true)
    Appointment patientDtoToAppointment(PatientNewAppointmentDto dto,
                                        Integer patientId,
                                        @Context DoctorService doctorService,
                                        @Context PatientService patientService,
                                        @Context UserRole role);

    /**
     * Maps an AdminNewAppointmentDto to an Appointment.
     *
     * @param dto            adminNewAppointmentDto to map
     * @param doctorService  doctorService to get doctor
     * @param patientService patientService to get patient
     * @param role           role of the user that is asking for the mapping
     * @return appointment
     */
    @Mapping(source = DOCTOR_ID, target = DOCTOR, qualifiedByName = DOC_MAPPER_ID)
    @Mapping(source = PATIENT_ID, target = PATIENT, qualifiedByName = PAT_MAPPER_ID)
    @Mapping(target = DATE_APPOINTMENT, source = DATE_APPOINTMENT, dateFormat = DATE_TIME_FORMAT)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = PRESCRIPTIONS, ignore = true)
    Appointment adminDtoToAppointment(AdminNewAppointmentDto dto,
                                      @Context DoctorService doctorService,
                                      @Context PatientService patientService,
                                      @Context UserRole role);

    /**
     * Maps a PatchAppointmentDto to an Appointment.
     *
     * @param patchAppDto    appointmentDto to map
     * @param doctorService  doctorService to get doctor
     * @param patientService patientService to get patient
     * @param role           role of the user
     * @return appointment
     */
    @Mapping(source = DOCTOR_ID, target = DOCTOR, qualifiedByName = DOC_MAPPER_ID)
    @Mapping(source = PATIENT_ID, target = PATIENT, qualifiedByName = PAT_MAPPER_ID)
    @Mapping(target = DATE_APPOINTMENT, source = DATE_APPOINTMENT, dateFormat = DATE_TIME_FORMAT)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = PRESCRIPTIONS, ignore = true)
    @SuppressWarnings("PMD.CommentSize")
    Appointment patchDtoToAppointment(PatchAppointmentDto patchAppDto,
                                      @Context DoctorService doctorService,
                                      @Context PatientService patientService,
                                      @Context UserRole role);

    /**
     * Maps a Patient ID to a Patient entity.
     *
     * @param patId          id of the patient
     * @param patientService patientService to get patient
     * @param role           role of the user
     * @return patient
     */
    @Named(PAT_MAPPER_ID)
    default Patient mapPatient(final Integer patId, @Context final PatientService patientService, @Context final UserRole role) {
        return patId == null ? null : patientService.getPatientEntityById(patId, role);
    }

    /**
     * Maps a Doctor ID to a Doctor entity.
     *
     * @param docId         id of the doctor
     * @param doctorService doctorService to get doctor
     * @param role          role of the user
     * @return doctor
     */
    @Named(DOC_MAPPER_ID)
    default Doctor mapDoctor(final Integer docId, @Context final DoctorService doctorService, @Context final UserRole role) {
        return docId == null ? null : doctorService.getDoctorEntityById(docId, role);
    }
}
