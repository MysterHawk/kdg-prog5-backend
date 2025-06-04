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

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(PrescriptionApiController.class);
    private final PrescriptionService prescriptionService;
    private final AppointmentService appointmentService;
    private final PrescriptionMapper prescriptionMapper;

    public PrescriptionApiController(final PrescriptionService prescriptionService, final AppointmentService appointmentService, final PrescriptionMapper prescriptionMapper) {
        this.prescriptionService = prescriptionService;
        this.appointmentService = appointmentService;
        this.prescriptionMapper = prescriptionMapper;
    }

    // I have not implemented GET all prescriptions or GET(id) prescriptions because they are not needed for the frontend.
    // usually they come bundled with appointment when needed.

    @PostMapping()
    @PreAuthorize("@authorizationService.canCreatePrescription(principal)")
    public ResponseEntity<PrescriptionDto> createPrescription(@RequestBody @Valid final PrescriptionDto prescriptionDto, @AuthenticationPrincipal final CustomUser userDetails) {
        LOGGER.info("Creating prescription: {}", prescriptionDto);
        return ResponseEntity.ok(
                prescriptionMapper.toPrescriptionDto(
                        prescriptionService.createPrescription(
                                prescriptionMapper.toPrescription(prescriptionDto, userDetails, appointmentService)
                        )
                )
        ); // 201 Created

    }

    @PutMapping("/{id}")
    @PreAuthorize("@authorizationService.canUpdatePrescription(principal, #id)")
    public ResponseEntity<Void> updatePrescription(@PathVariable final Integer id,
                                                   @RequestBody @Valid final PrescriptionDto prescriptionDto,
                                                   @AuthenticationPrincipal final CustomUser userDetails) {
        LOGGER.info("Updating prescription with id: {}", id);

        prescriptionService.updatePrescription(
                prescriptionService.getPrescriptionById(id, userDetails.getRole()),
                prescriptionMapper.toPrescription(prescriptionDto, userDetails, appointmentService)
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@authorizationService.canDeletePrescription(principal, #id)")
    public ResponseEntity<Void> deletePrescription(@PathVariable final Integer id, @AuthenticationPrincipal final CustomUser userDetails) {
        LOGGER.info("Deleting prescription with id: {}", id);

        prescriptionService.deletePrescription(
                prescriptionService.getPrescriptionById(id, userDetails.getRole())
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
