package be.kdg.prog5.hcs.dto.mapper;

import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.dto.PatientDto;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface PatientMapper {
    PatientDto toPatientDto(Patient patient);
}

