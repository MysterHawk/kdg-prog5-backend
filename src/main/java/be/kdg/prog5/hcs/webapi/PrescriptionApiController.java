package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.webapi.dto.PrescriptionDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PrescriptionMapper;
import be.kdg.prog5.hcs.service.PrescriptionService;
import jakarta.validation.Valid;
import org.mapstruct.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * This class is the controller for the Prescription API REST endpoints.
 */
@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(PrescriptionApiController.class);
    private final PrescriptionService prescriptionService;
    private final AppointmentService appointmentService;
    private final PrescriptionMapper prescriptionMapper;

    /**
     * @param prescriptionService the service that handles the business logic for prescriptions
     * @param appointmentService the service that handles the business logic for appointments
     * @param prescriptionMapper the mapper that maps between Prescription and PrescriptionDto
     */
    public PrescriptionApiController(final PrescriptionService prescriptionService, final AppointmentService appointmentService, final PrescriptionMapper prescriptionMapper) {
        this.prescriptionService = prescriptionService;
        this.appointmentService = appointmentService;
        this.prescriptionMapper = prescriptionMapper;
    }

    // I have not implemented GET all prescriptions or GET(id) prescriptions because they are not needed for the frontend.
    // usually they come bundled with appointment when needed.

    /**
     * POST /api/prescriptions
     *
     * @param prescriptionDto the prescription to create
     * @param userDetails the user that is creating the prescription
     * @return the created prescription
     */
    @PostMapping
    @PreAuthorize("@authorizationService.canCreatePrescription(principal)")
    public ResponseEntity<PrescriptionDto> createPrescription(@RequestBody @Valid final PrescriptionDto prescriptionDto, @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Creating prescription: {}", prescriptionDto);
        return ResponseEntity.ok(
                this.prescriptionMapper.toPrescriptionDto(
                        this.prescriptionService.createPrescription(
                                this.prescriptionMapper.toPrescription(prescriptionDto, userDetails, this.appointmentService)
                        )
                )
        ); // 201 Created

    }

    /**
     * PUT /api/prescriptions/{id}
     *
     * @param id the id of the prescription to update
     * @param prescriptionDto the prescription to update
     * @param userDetails the user that is updating the prescription
     * @return no content
     */
    @PutMapping("/{id}")
    @PreAuthorize("@authorizationService.canUpdatePrescription(principal, #id)")
    public ResponseEntity<Void> updatePrescription(@PathVariable final Integer id,
                                                   @RequestBody @Valid final PrescriptionDto prescriptionDto,
                                                   @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Updating prescription with id: {}", id);

        this.prescriptionService.updatePrescription(
                this.prescriptionService.getPrescriptionById(id, userDetails.getRole()),
                this.prescriptionMapper.toPrescription(prescriptionDto, userDetails, this.appointmentService)
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }

    /**
     *  DELETE /api/prescriptions/{id}
     *
     * @param id the id of the prescription to delete
     * @param userDetails the user that is deleting the prescription
     * @return no content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@authorizationService.canDeletePrescription(principal, #id)")
    public ResponseEntity<Void> deletePrescription(@PathVariable final Integer id, @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Deleting prescription with id: {}", id);

        this.prescriptionService.deletePrescription(
                this.prescriptionService.getPrescriptionById(id, userDetails.getRole())
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
