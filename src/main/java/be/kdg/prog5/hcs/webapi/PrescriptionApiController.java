package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.dto.DoctorDto;
import be.kdg.prog5.hcs.dto.PrescriptionDto;
import be.kdg.prog5.hcs.dto.mapper.PrescriptionMapper;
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

    public PrescriptionApiController(PrescriptionService prescriptionService, PrescriptionMapper prescriptionMapper) {
        this.prescriptionService = prescriptionService;
        this.prescriptionMapper = prescriptionMapper;
    }

    @PostMapping()
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<PrescriptionDto> createPrescription(@RequestBody @Valid PrescriptionDto prescriptionDto) {
        LOGGER.info("Creating prescription: {}", prescriptionDto);
        return ResponseEntity.ok(
                prescriptionMapper.toPrescriptionDto(
                        prescriptionService.addPrescription(
                                prescriptionMapper.toPrescription(prescriptionDto)
                        )
                )
        );

    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<Void> updatePrescription(@PathVariable Integer id, @RequestBody @Valid PrescriptionDto prescriptionDto) {
        LOGGER.info("Updating prescription with id: {}", id);

        prescriptionService.updatePrescription(id,
                prescriptionMapper.toPrescription(prescriptionDto)
        );

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<Void> deletePrescription(@PathVariable Integer id) {
        LOGGER.info("Deleting prescription with id: {}", id);
        prescriptionService.deletePrescription(prescriptionService.getPrescriptionById(id));
        return ResponseEntity.noContent().build();
    }
}
