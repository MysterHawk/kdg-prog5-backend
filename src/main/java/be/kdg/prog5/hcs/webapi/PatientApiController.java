package be.kdg.prog5.hcs.webapi;

import java.util.List;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.PatientService;
import be.kdg.prog5.hcs.webapi.dto.PatchPatientDto;
import be.kdg.prog5.hcs.webapi.dto.PatientDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PatientMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for the patient API REST endpoints.
 */
@RestController
@AllArgsConstructor
@RequestMapping("/api/patients")
public class PatientApiController {
    /**
     * * Logger for the PatientApiController.
     */
    private final Logger logger = LoggerFactory.getLogger(PatientApiController.class);
    /**
     * * Service for handling patient-related operations.
     */
    private final PatientService patientService;
    /**
     * * Mapper for converting between Patient and PatientDto.
     */
    private final PatientMapper patientMapper;

    /**
     * PATCH /api/patients/{id}.
     *
     * @param patId       the id of the patient to update
     * @param patientDto  the patient data to update
     * @param userDetails the user details of the authenticated user
     * @return a response entity with no content
     */
    @PatchMapping("{id}")
    @PreAuthorize("@authorizationService.canUpdatePatient(principal, #patId)")
    public ResponseEntity<Void> updatePatient(
            @PathVariable("id") final Integer patId,
            @RequestBody @Valid final PatchPatientDto patientDto,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("updatePatient api called");

        this.patientService.updatePatient(
                this.patientService.getPatientById(patId, userDetails.getRole()),
                this.patientMapper.patchDtoToPatient(patientDto)
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }

    /**
     * GET /api/patients.
     *
     * @param userDetails the user details of the authenticated user
     * @return a response entity with a list of patient DTOs
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllPatients(principal)")
    public ResponseEntity<List<PatientDto>> getAllPatients(@AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("getAllPatients api called");

        final ResponseEntity<List<PatientDto>> body;

        final List<PatientDto> patients = this.patientService
                .getAllPatients(
                        userDetails.getRole(),
                        userDetails.getPatientId()
                ).stream()
                .map(this.patientMapper::toPatientDto)
                .toList();

        if (patients.isEmpty()) {
            body = ResponseEntity.noContent().build(); // 204 No Content
        } else {
            body = ResponseEntity.ok(patients); // 200 OK
        }

        return body;
    }

    /**
     * GET /api/patients/{id}.
     *
     * @param patId       the id of the patient to be retrieved
     * @param userDetails the user details of the authenticated user
     * @return a response entity with a patient DTO
     */
    @GetMapping("/{id}")
    @PreAuthorize("@authorizationService.canReadPatient(principal, #patId)")
    public ResponseEntity<PatientDto> getPatientById(@PathVariable("id") final Integer patId, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("getPatientById api called");
        return ResponseEntity.ok(
                this.patientMapper.toPatientDto(
                        this.patientService.getPatientById(patId, userDetails.getRole())
                )
        ); // 200 OK
    }

    /**
     * DELETE /api/patients/{id}.
     *
     * @param patId       the id of the patient to be deleted
     * @param userDetails the user details of the authenticated user
     * @return a response entity with no content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@authorizationService.canDeletePatient(principal, #patId)")
    public ResponseEntity<Void> deletePatient(@PathVariable("id") final Integer patId, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("deletePatient api called");

        this.patientService.deletePatient(
                this.patientService.getPatientById(patId, userDetails.getRole())
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }

    /**
     * POST /api/patients.
     *
     * @param patientDto the patient DTO to be created
     * @return a response entity with a patient DTO
     */
    @PostMapping
    @PreAuthorize("@authorizationService.canCreatePatient(principal)")
    public ResponseEntity<PatientDto> createPatient(@RequestBody @Valid final PatientDto patientDto) {
        this.logger.info("createPatient api called");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                this.patientMapper.toPatientDto(
                        this.patientService.createPatient(
                                this.patientMapper.toPatient(patientDto)
                        )
                )
        ); // 201 Created
    }
}
