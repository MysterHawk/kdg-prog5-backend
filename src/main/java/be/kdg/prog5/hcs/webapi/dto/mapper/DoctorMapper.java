package be.kdg.prog5.hcs.webapi.dto.mapper;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.webapi.dto.DoctorDto;
import be.kdg.prog5.hcs.webapi.dto.PatchDoctorDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

/**
 * Mapper for Doctor dto
 */
@Mapper(componentModel = SPRING)
public interface DoctorMapper {
    /**
     * * Constant for the appointments' field in DoctorDto and Doctor.
     */
    String APPOINTMENTS = "appointments";
    /**
     * * Constant for the birthDate field in DoctorDto and Doctor.
     */
    String BIRTH_DATE = "birthDate";
    /**
     * * Constant for the date format used in DoctorDto and Doctor.
     */
    String DATE_FORMAT = "yyyy-MM-dd";
    /**
     * * Constant for the gender field in DoctorDto and Doctor.
     */
    String GENDER = "gender";

    /**
     * @param doctor doctor to map
     * @return mapped doctor dto
     */
    @Mapping(target = BIRTH_DATE, source = BIRTH_DATE, dateFormat = DATE_FORMAT)
    @Mapping(target = GENDER, source = GENDER)
    DoctorDto toDoctorDto(Doctor doctor);

    /**
     * @param doctorDto doctor dto to map
     * @return mapped doctor
     */
    @Mapping(target = BIRTH_DATE, source = BIRTH_DATE, dateFormat = DATE_FORMAT)
    @Mapping(target = GENDER, source = GENDER)
    @Mapping(target = APPOINTMENTS, ignore = true)
    Doctor toDoctor(DoctorDto doctorDto);

    /**
     * @param patchDoctorDto doctor dto to map
     * @return mapped doctor
     */
    @Mapping(target = BIRTH_DATE, source = BIRTH_DATE, dateFormat = DATE_FORMAT)
    @Mapping(target = GENDER, source = GENDER)
    @Mapping(target = APPOINTMENTS, ignore = true)
    @Mapping(target = "id", ignore = true)
    Doctor patchDtoToDoctor(PatchDoctorDto patchDoctorDto);
}