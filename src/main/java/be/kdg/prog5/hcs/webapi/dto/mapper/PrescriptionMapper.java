package be.kdg.prog5.hcs.webapi.dto.mapper;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.webapi.dto.NewPrescriptionDto;
import be.kdg.prog5.hcs.webapi.dto.PrescriptionDto;
import be.kdg.prog5.hcs.webapi.dto.PutPrescriptionDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Mapper for Prescription and PrescriptionDto.
 */
@Mapper(componentModel = "spring")
public interface PrescriptionMapper {

    /**
     * * Constant for the appointment field in PrescriptionDto and Prescription.
     */
    String APPOINTMENT = "appointment";
    /**
     * * Constant for the appointmentId field in PrescriptionDto and Prescription.
     */
    String APPOINTMENT_ID = "appointmentId";
    /**
     * * Constant for the id of the appointment mapper method.
     */
    String APP_MAPPER_ID = "appointmentIdToAppointment";

    /**
     * Maps a Prescription to a PrescriptionDto.
     *
     * @param prescription the prescription to map
     * @return the mapped PrescriptionDto
     */
    @Mapping(source = "appointment.id", target = APPOINTMENT_ID)
    PrescriptionDto toPrescriptionDto(Prescription prescription);

    /**
     * Maps a PrescriptionDto to a Prescription.
     *
     * @param dto         the PrescriptionDto to map
     * @param userDetails the user details
     * @param service     the appointment service
     * @return the mapped Prescription
     */
    @Mapping(source = APPOINTMENT_ID, target = APPOINTMENT, qualifiedByName = APP_MAPPER_ID)
    Prescription toPrescription(PrescriptionDto dto, @Context CustomUser userDetails, @Context AppointmentService service);

    /**
     * Maps a PutPrescriptionDto to a Prescription.
     *
     * @param dto         the PrescriptionDto to map
     * @param userDetails the user details
     * @param service     the appointment service
     * @return the mapped Prescription
     */
    @Mapping(source = APPOINTMENT_ID, target = APPOINTMENT, qualifiedByName = APP_MAPPER_ID)
    @Mapping(target = "id", ignore = true) // Ignore id for updates
    Prescription toPrescription(PutPrescriptionDto dto, @Context CustomUser userDetails, @Context AppointmentService service);

    /**
     * Maps a PutPrescriptionDto to a Prescription.
     *
     * @param dto         the PrescriptionDto to map
     * @param userDetails the user details
     * @param service     the appointment service
     * @return the mapped Prescription
     */
    @Mapping(source = APPOINTMENT_ID, target = APPOINTMENT, qualifiedByName = APP_MAPPER_ID)
    @Mapping(target = "id", ignore = true) // Ignore id for new prescriptions
    Prescription toPrescription(NewPrescriptionDto dto, @Context CustomUser userDetails, @Context AppointmentService service);

    /**
     * Maps a PrescriptionType to a String.
     *
     * @param type the PrescriptionType to map
     * @return the mapped String
     */
    // Custom mapping: enum -> String
    default String map(final PrescriptionType type) {
        return type != null ? type.name() : null;
    }

    /**
     * Maps a String to a PrescriptionType.
     *
     * @param type the String to map
     * @return the mapped PrescriptionType
     */
    // Custom mapping: String -> enum with exception
    default PrescriptionType map(final String type) {
        try {
            return type.isEmpty() ? null : PrescriptionType.valueOf(type);
        } catch (IllegalArgumentException e) {
            throw NotFoundException.forPrescriptionType(type, e);
        }
    }

    /**
     * Maps an appointment id to an Appointment.
     * @param appId       the appointment id to map
     * @param userDetails the user details
     * @param service     the appointment service
     * @return the mapped Appointment
     */
    @Named(APP_MAPPER_ID)
    default Appointment mapAppointment(final Integer appId, @Context final CustomUser userDetails, @Context final AppointmentService service) {
        return service.getAppointmentEntityById(appId, userDetails.getRole(), userDetails.getDoctorId(), userDetails.getPatientId());
    }
}
