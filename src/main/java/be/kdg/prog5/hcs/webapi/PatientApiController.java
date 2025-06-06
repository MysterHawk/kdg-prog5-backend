package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.PatientDto;
import be.kdg.prog5.hcs.webapi.dto.PatchPatientDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PatientMapper;
import be.kdg.prog5.hcs.service.PatientService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientApiController.class);
    private final PatientService patientService;
    private final PatientMapper patientMapper;

    public PatientApiController(final PatientService patientService, final PatientMapper patientMapper) {
        this.patientService = patientService;
        this.patientMapper = patientMapper;
    }

    @PatchMapping("{id}")
    @PreAuthorize("@authorizationService.canUpdatePatient(principal, #id)")
    public ResponseEntity<Void> updatePatient(
            @PathVariable final Integer id,
            @RequestBody @Valid final PatchPatientDto patientDto,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("updatePatient api called");

        this.patientService.updatePatient(
                this.patientService.getPatientById(id, userDetails.getRole()),
                this.patientMapper.patchDtoToPatient(patientDto)
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllPatients(principal)")
    public ResponseEntity<List<PatientDto>> getAllPatients(@AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("getAllPatients api called");

        final List<PatientDto> patients = this.patientService
                .getAllPatients(
                        userDetails.getRole(),
                        userDetails.getPatient_id()
                ).stream()
                .map(this.patientMapper::toPatientDto)
                .toList();

        if(patients.isEmpty()){
            return ResponseEntity.noContent().build(); // 204 No Content
        }

        return ResponseEntity.ok(patients); // 200 OK
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorizationService.canReadPatient(principal, #id)")
    public ResponseEntity<PatientDto> getPatientById(@PathVariable final Integer id, @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("getPatientById api called");
        return ResponseEntity.ok(
                this.patientMapper.toPatientDto(
                        this.patientService.getPatientById(id, userDetails.getRole())
                )
        ); // 200 OK
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@authorizationService.canDeletePatient(principal, #id)")
    public ResponseEntity<Void> deletePatient(@PathVariable final Integer id, @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("deletePatient api called");

        this.patientService.deletePatient(
                this.patientService.getPatientById(id, userDetails.getRole())
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @PostMapping
    @PreAuthorize("@authorizationService.canCreatePatient(principal)")
    public ResponseEntity<PatientDto> createPatient(@RequestBody @Valid final PatientDto patientDto) {
        this.LOGGER.info("createPatient api called");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                this.patientMapper.toPatientDto(
                        this.patientService.createPatient(
                                this.patientMapper.toPatient(patientDto)
                        )
                )
        ); // 201 Created
    }
}
