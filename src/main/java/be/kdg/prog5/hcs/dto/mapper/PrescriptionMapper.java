package be.kdg.prog5.hcs.dto.mapper;

import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.dto.PrescriptionDto;
import be.kdg.prog5.hcs.service.AppointmentService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", uses = {AppointmentService.class})
public interface PrescriptionMapper {

    @Mapping(source = "appointment.id", target = "appointmentId")
    PrescriptionDto toPrescriptionDto(Prescription prescription);

    @Mapping(source = "appointmentId", target = "appointment", qualifiedByName = "appointmentIdToAppointment")
    Prescription toPrescription(PrescriptionDto dto);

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
}
