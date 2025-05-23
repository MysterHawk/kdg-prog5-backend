package be.kdg.prog5.hcs.webapi.dto.mapper;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.webapi.dto.DoctorDto;
import be.kdg.prog5.hcs.webapi.dto.PatchDoctorDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface DoctorMapper {
    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender")
    })
    DoctorDto toDoctorDto(Doctor doctor);
    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender"),
            @Mapping(target = "appointments", ignore = true)
    })
    Doctor toDoctor(DoctorDto doctorDto);

    @Mappings({
            @Mapping(target = "birthDate", source = "birthDate", dateFormat = "yyyy-MM-dd"),
            @Mapping(target = "gender", source = "gender"),
            @Mapping(target = "appointments", ignore = true),
            @Mapping(target = "id", ignore = true)
    })
    Doctor patchDtoToDoctor(PatchDoctorDto patchDoctorDto);
}