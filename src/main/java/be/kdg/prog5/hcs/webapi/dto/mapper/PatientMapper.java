package be.kdg.prog5.hcs.webapi.dto.mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.webapi.dto.NewPatientDto;
import be.kdg.prog5.hcs.webapi.dto.PatchPatientDto;
import be.kdg.prog5.hcs.webapi.dto.PatientDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for Patient dto.
 */
@Mapper(componentModel = SPRING)
public interface PatientMapper {
    /**
     * * Constant for the appointments' field in PatientDto and Patient.
     */
    String APPOINTMENTS = "appointments";
    /**
     * * Constant for the birthDate field in PatientDto and Patient.
     */
    String BIRTH_DATE = "birthDate";
    /**
     * * Constant for the date format used in PatientDto and Patient.
     */
    String DATE_FORMAT = "yyyy-MM-dd";
    /**
     * * Constant for the gender field in PatientDto and Patient.
     */
    String GENDER = "gender";

    /**
     * Maps a Patient to a PatientDto.
     * @param patient Patient object
     * @return PatientDto object
     */
    @Mapping(target = BIRTH_DATE, source = BIRTH_DATE, dateFormat = DATE_FORMAT)
    @Mapping(target = GENDER, source = GENDER)
    PatientDto toPatientDto(Patient patient);

    /**
     * Maps a PatientDto to a Patient object.
     * @param patientDto PatientDto object
     * @return Patient object
     */
    @Mapping(target = BIRTH_DATE, source = BIRTH_DATE, dateFormat = DATE_FORMAT)
    @Mapping(target = GENDER, source = GENDER)
    @Mapping(target = APPOINTMENTS, ignore = true)
    Patient toPatient(PatientDto patientDto);

    /**
     * Maps a NewPatientDto to a Patient object.
     * @param newPatDto NewPatientDto object to map
     * @return Patient object
     */
    @Mapping(target = BIRTH_DATE, source = BIRTH_DATE, dateFormat = DATE_FORMAT)
    @Mapping(target = GENDER, source = GENDER)
    @Mapping(target = APPOINTMENTS, ignore = true)
    @Mapping(target = "id", ignore = true) // Ignore the ID field as it is not provided in NewPatientDto
    Patient toPatient(NewPatientDto newPatDto);


    /**
     * Maps a PatchPatientDto to a Patient object.
     * @param patchPatientDto PatchPatientDto object
     * @return Patient object
     */
    @Mapping(target = BIRTH_DATE, source = BIRTH_DATE, dateFormat = DATE_FORMAT)
    @Mapping(target = GENDER, source = GENDER)
    @Mapping(target = APPOINTMENTS, ignore = true)
    @Mapping(target = "id", ignore = true)
    Patient patchDtoToPatient(PatchPatientDto patchPatientDto);
}

