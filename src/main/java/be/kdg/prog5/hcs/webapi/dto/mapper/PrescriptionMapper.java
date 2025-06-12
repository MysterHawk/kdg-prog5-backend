package be.kdg.prog5.hcs.webapi.dto.mapper;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.webapi.dto.PrescriptionDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Mapper for Prescription and PrescriptionDto
 */
@Mapper(componentModel = "spring")
public interface PrescriptionMapper {

    /**
     * @param prescription the prescription to map
     * @return the mapped PrescriptionDto
     */
    @Mapping(source = "appointment.id", target = "appointmentId")
    PrescriptionDto toPrescriptionDto(Prescription prescription);

    /**
     * @param dto         the PrescriptionDto to map
     * @param userDetails the user details
     * @param service     the appointment service
     * @return the mapped Prescription
     */
    @Mapping(source = "appointmentId", target = "appointment", qualifiedByName = "appointmentIdToAppointment")
    Prescription toPrescription(PrescriptionDto dto, @Context CustomUser userDetails, @Context AppointmentService service);

    /**
     * @param type the PrescriptionType to map
     * @return the mapped String
     */
    // Custom mapping: enum -> String
    default String map(PrescriptionType type) {
        return type != null ? type.name() : null;
    }

    /**
     * @param type the String to map
     * @return the mapped PrescriptionType
     */
    // Custom mapping: String -> enum with exception
    default PrescriptionType map(String type) {
        try {
            return PrescriptionType.valueOf(type);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw NotFoundException.forPrescriptionType(type);
        }
    }

    /**
     * @param id          the appointment id to map
     * @param userDetails the user details
     * @param service     the appointment service
     * @return the mapped Appointment
     */
    @Named("appointmentIdToAppointment")
    default Appointment mapAppointment(Integer id, @Context CustomUser userDetails, @Context AppointmentService service) {
        return service.getAppointmentById(id, userDetails.getRole(), userDetails.getDoctorId(), userDetails.getPatientId());
    }
}
