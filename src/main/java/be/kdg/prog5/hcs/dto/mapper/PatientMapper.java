package be.kdg.prog5.hcs.dto.mapper;

import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.dto.PatientDto;
import be.kdg.prog5.hcs.dto.PatientPatchDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface PatientMapper {
    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender")
    })
    PatientDto toPatientDto(Patient patient);
    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender"),
            @Mapping(target = "appointments", ignore = true)
    })
    Patient toPatient(PatientDto patientDto);

    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender"),
            @Mapping(target = "appointments", ignore = true),
            @Mapping(target = "id", ignore = true)
    })
    Patient patchDtoToPatient(PatientPatchDto patientPatchDto);
}

