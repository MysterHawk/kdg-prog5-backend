package be.kdg.prog5.hcs.webapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Prescription DTO to represent the prescription data during the response of the web API.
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
    private String name;
    /**
     * Quantity of the prescription item.
     */
    private int quantity;
    /**
     * Description of the prescription item.
     */
    private String description;
    /**
     * Type of the prescription item.
     */
   private String prescriptionType;
    /**
     * ID of the appointment associated with this prescription.
     */
    private Integer appointmentId;
}
