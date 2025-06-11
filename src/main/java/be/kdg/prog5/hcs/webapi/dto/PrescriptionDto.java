package be.kdg.prog5.hcs.webapi.dto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Prescription DTO to represent the prescription data during the request (POST) and response.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionDto {
    private Integer id;
    @NotBlank(message = "Name cannot be blank")
    private String name;
    @NotNull(message = "Quantity cannot be null")
    @Positive(message = "Quantity must be greater than 0")
    private int quantity;
    @NotBlank(message = "Description cannot be blank")
    private String description;
    @Pattern(regexp = "^(MEDICATION|THERAPY|DIET|LAB_TEST|REFILL|MEDICAL_LEAVE|OTHER)$", message = "Prescription type must be one of: MEDICATION, THERAPY, DIET, LAB_TEST, REFILL, MEDICAL_LEAVE, OTHER")
    private String prescriptionType;
    @NotNull(message = "Appointment ID cannot be null")
    @Positive(message = "Appointment ID must be greater than 0")
    private Integer appointmentId;
}
