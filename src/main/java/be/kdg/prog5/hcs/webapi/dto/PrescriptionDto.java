package be.kdg.prog5.hcs.webapi.dto;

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
@SuppressWarnings("PMD.CommentSize")
public class PrescriptionDto {
    /**
     * Unique identifier for the prescription.
     */
    @SuppressWarnings("PMD.ShortVariable")
    private Integer id;
    /**
     * Name of the prescription item.
     */
    @NotBlank(message = "Name cannot be blank")
    private String name;
    /**
     * Quantity of the prescription item.
     */
    @NotNull(message = "Quantity cannot be null")
    @Positive(message = "Quantity must be greater than 0")
    private int quantity;
    /**
     * Description of the prescription item.
     */
    @NotBlank(message = "Description cannot be blank")
    private String description;
    /**
     * Type of the prescription item.
     */
    @Pattern(regexp = "^(MEDICATION|THERAPY|DIET|LAB_TEST|REFILL|MEDICAL_LEAVE|OTHER)$", message = "Prescription type must be one of: MEDICATION, THERAPY, DIET, LAB_TEST, REFILL, MEDICAL_LEAVE, OTHER")
    private String prescriptionType;
    /**
     * ID of the appointment associated with this prescription.
     */
    @NotNull(message = "Appointment ID cannot be null")
    @Positive(message = "Appointment ID must be greater than 0")
    private Integer appointmentId;
}
