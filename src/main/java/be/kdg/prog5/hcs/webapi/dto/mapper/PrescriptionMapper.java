package be.kdg.prog5.hcs.webapi.dto.mapper;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.PrescriptionDto;
import be.kdg.prog5.hcs.service.AppointmentService;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface PrescriptionMapper {

    @Mapping(source = "appointment.id", target = "appointmentId")
    PrescriptionDto toPrescriptionDto(Prescription prescription);

    @Mapping(source = "appointmentId", target = "appointment", qualifiedByName = "appointmentIdToAppointment")
    Prescription toPrescription(PrescriptionDto dto, @Context CustomUser userDetails, @Context AppointmentService service);

    // Custom mapping: enum -> String
    default String map(PrescriptionType type) {
        return type != null ? type.name() : null;
    }

    // Custom mapping: String -> enum with exception
    default PrescriptionType map(String type) {
        try {
            return PrescriptionType.valueOf(type);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw NotFoundException.forPrescriptionType(type);
        }
    }

    @Named("appointmentIdToAppointment")
    default Appointment mapAppointment(Integer id, @Context CustomUser userDetails, @Context AppointmentService service) {
        return service.getAppointmentById(id, userDetails.getRole(), userDetails.getDoctor_id(), userDetails.getPatient_id());
    }
}
