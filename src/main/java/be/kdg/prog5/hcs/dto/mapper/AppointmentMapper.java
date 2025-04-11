package be.kdg.prog5.hcs.dto.mapper;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.dto.AppointmentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, uses = {DoctorMapper.class, PatientMapper.class})
public interface AppointmentMapper {
    AppointmentDto toAppointmentDto(Appointment appointment);
}
