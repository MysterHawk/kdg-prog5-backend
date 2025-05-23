package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.webapi.dto.PrescriptionDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PrescriptionMapper;
import be.kdg.prog5.hcs.service.PrescriptionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(PrescriptionApiController.class);
    private final PrescriptionService prescriptionService;
    private final PrescriptionMapper prescriptionMapper;

    public PrescriptionApiController(final PrescriptionService prescriptionService, final PrescriptionMapper prescriptionMapper) {
        this.prescriptionService = prescriptionService;
        this.prescriptionMapper = prescriptionMapper;
    }

    // I have not implemented GET all prescriptions or GET(id) prescriptions because they are not needed for the frontend.
    // usually they come bundled with appointment when needed.

    @PostMapping()
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<PrescriptionDto> createPrescription(@RequestBody @Valid final PrescriptionDto prescriptionDto) {
        LOGGER.info("Creating prescription: {}", prescriptionDto);
        return ResponseEntity.ok(
                prescriptionMapper.toPrescriptionDto(
                        prescriptionService.createPrescription(
                                prescriptionMapper.toPrescription(prescriptionDto)
                        )
                )
        ); // 201 Created

    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<Void> updatePrescription(@PathVariable final Integer id, @RequestBody @Valid final PrescriptionDto prescriptionDto) {
        LOGGER.info("Updating prescription with id: {}", id);

        prescriptionService.updatePrescription(id,
                prescriptionMapper.toPrescription(prescriptionDto)
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<Void> deletePrescription(@PathVariable final Integer id) {
        LOGGER.info("Deleting prescription with id: {}", id);
        prescriptionService.deletePrescription(prescriptionService.getPrescriptionById(id));
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
