package be.kdg.prog5.hcs.dto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionDto {
    private int id;
    @NotBlank(message = "Name cannot be blank")
    private String name;
    @NotNull(message = "Quantity cannot be null")
    private int quantity;
    @NotBlank(message = "Description cannot be blank")
    private String description;
    @Pattern(regexp = "^(MEDICATION|THERAPY|DIET|LAB_TEST|REFILL|MEDICAL_LEAVE|OTHER)$", message = "Prescription type must be one of: MEDICATION, THERAPY, DIET, LAB_TEST, REFILL, MEDICAL_LEAVE, OTHER")
    private String prescriptionType;
    @NotNull(message = "Appointment ID cannot be null")
    private int appointmentId;
}
