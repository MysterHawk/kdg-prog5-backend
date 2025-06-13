package be.kdg.prog5.hcs.helpers;

import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Helper class for converting objects to JSON strings and vice versa.
 */
@Component
@SuppressWarnings("PMD.AtLeastOneConstructor")
public class DtoHelper {
    /**
     * Helper method to convert an object to JSON string using Jackson ObjectMapper
     */
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * Helper method to convert an object to JSON string
     *
     * @param obj object to convert to JSON string
     * @return JSON string
     */
    // Convert an object to JSON string
    public String asJsonString(final Object obj) {
        try {
            return this.objectMapper.writeValueAsString(obj);
        } catch (final JsonProcessingException e) {
            throw new IllegalArgumentException("Could not convert object to JSON string", e);
        }
    }

    /**
     * Helper method to convert a JSON string to a list of AppointmentDto
     *
     * @param jsonResponse JSON string to convert to a list of AppointmentDto
     * @return list of AppointmentDto
     * @throws JsonProcessingException if the JSON string cannot be processed
     */
    // Convert JSON string to List of AppointmentDto
    public List<AppointmentDto> convertJsonToAppointmentDto(final String jsonResponse) throws JsonProcessingException {
        return this.objectMapper.readValue(jsonResponse, new TypeReference<>() {
        });
    }

    /**
     * Helper method to create PatchAppointmentDto
     *
     * @param doctorId  doctor id
     * @param patientId patient id
     * @param dateTime  date time
     * @param location  location
     * @return patch appointment dto
     */
    @SuppressWarnings("PMD.CommentSize")
    public PatchAppointmentDto createPatchAppointmentDto(final Integer doctorId, final Integer patientId,
                                                         final LocalDateTime dateTime, final String location) {
        final PatchAppointmentDto dto = new PatchAppointmentDto();
        dto.setDoctorId(doctorId);
        dto.setPatientId(patientId);
        dto.setDateAppointment(DateTimeHelper.formatDateTime(dateTime));
        dto.setLocation(location);
        return dto;
    }
}
