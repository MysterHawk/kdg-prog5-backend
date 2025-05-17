package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.dto.DoctorDto;
import be.kdg.prog5.hcs.dto.PatientDto;
import be.kdg.prog5.hcs.dto.PatientPatchDto;
import be.kdg.prog5.hcs.service.PatientService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
public class PatientApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientApiController.class);
    private final PatientService patientService;

    public PatientApiController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PatchMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<Void> updatePatient(@PathVariable Integer id, @RequestBody @Valid PatientPatchDto patientDto) {
        LOGGER.info("updatePatient api called");
        patientService.updatePatient(id, patientDto);
        return ResponseEntity.noContent().build();
    }
}
