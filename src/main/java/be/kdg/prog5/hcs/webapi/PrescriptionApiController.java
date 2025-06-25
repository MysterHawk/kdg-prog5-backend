package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.service.PrescriptionService;
import be.kdg.prog5.hcs.webapi.dto.PrescriptionDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PrescriptionMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * This class is the controller for the Prescription API REST endpoints.
 */
@RestController
@AllArgsConstructor
@RequestMapping("/api/prescriptions")
public class PrescriptionApiController {
    /**
     * * Logger for the PrescriptionApiController.
     */
    private final Logger logger = LoggerFactory.getLogger(PrescriptionApiController.class);
    /**
     * * Service for handling prescription related operations.
     */
    private final PrescriptionService presService;
    /**
     * * Service for handling appointment related operations.
     */
    private final AppointmentService appService;
    /**
     * * Mapper for converting between Prescription and PrescriptionDto.
     */
    private final PrescriptionMapper presMapper;

    /**
     * POST /api/prescriptions.
     *
     * @param prescriptionDto the prescription to create
     * @param userDetails     the user that is creating the prescription
     * @return the created prescription
     */
    @PostMapping
    @PreAuthorize("@authorizationService.canCreatePrescription(principal)")
    public ResponseEntity<PrescriptionDto> createPrescription(@RequestBody @Valid final PrescriptionDto prescriptionDto, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Creating prescription: {}", prescriptionDto);
        return ResponseEntity.ok(
                this.presMapper.toPrescriptionDto(
                        this.presService.createPrescription(
                                this.presMapper.toPrescription(prescriptionDto, userDetails, this.appService)
                        )
                )
        ); // 201 Created

    }

    /**
     * PUT /api/prescriptions/{id}.
     *
     * @param presId          the id of the prescription to update
     * @param prescriptionDto the prescription to update
     * @param userDetails     the user that is updating the prescription
     * @return no content
     */
    @PutMapping("/{id}")
    @PreAuthorize("@authorizationService.canUpdatePrescription(principal, #presId)")
    public ResponseEntity<Void> updatePrescription(@PathVariable("id") final Integer presId,
                                                   @RequestBody @Valid final PrescriptionDto prescriptionDto,
                                                   @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Updating prescription with id: {}", presId);

        this.presService.updatePrescription(
                this.presService.getPrescriptionById(presId, userDetails.getRole()),
                this.presMapper.toPrescription(prescriptionDto, userDetails, this.appService)
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }

    /**
     * DELETE /api/prescriptions/{id}.
     *
     * @param presId      the id of the prescription to delete
     * @param userDetails the user that is deleting the prescription
     * @return no content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@authorizationService.canDeletePrescription(principal, #presId)")
    public ResponseEntity<Void> deletePrescription(@PathVariable("id") final Integer presId, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Deleting prescription with id: {}", presId);

        this.presService.deletePrescription(
                this.presService.getPrescriptionById(presId, userDetails.getRole())
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
