package be.kdg.prog5.hcs.webapi.dto.mapper;

import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.webapi.dto.PatientDto;
import be.kdg.prog5.hcs.webapi.dto.PatchPatientDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

/**
 *  Mapper for Patient dto
 */
@Mapper(componentModel = SPRING)
public interface PatientMapper {
    /**
     * @param patient Patient object
     * @return PatientDto object
     */
    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender")
    })
    PatientDto toPatientDto(Patient patient);

    /**
     * @param patientDto PatientDto object
     * @return Patient object
     */
    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender"),
            @Mapping(target = "appointments", ignore = true)
    })
    Patient toPatient(PatientDto patientDto);

    /**
     * @param patchPatientDto PatchPatientDto object
     * @return Patient object
     */
    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender"),
            @Mapping(target = "appointments", ignore = true),
            @Mapping(target = "id", ignore = true)
    })
    Patient patchDtoToPatient(PatchPatientDto patchPatientDto);
}

