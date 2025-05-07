package be.kdg.prog5.hcs.dto.mapper;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.dto.DoctorDto;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface DoctorMapper {
    DoctorDto toDoctorDto(Doctor doctor);
    Doctor toDoctor(DoctorDto doctorDto);
}