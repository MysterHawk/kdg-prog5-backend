package be.kdg.prog5.hcs.webapi;

import java.util.List;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.DoctorService;
import be.kdg.prog5.hcs.webapi.dto.DoctorDto;
import be.kdg.prog5.hcs.webapi.dto.NewDoctorDto;
import be.kdg.prog5.hcs.webapi.dto.PatchDoctorDto;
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
 * Controller for the Doctor API REST endpoints.
 */
@RestController
@AllArgsConstructor
@RequestMapping("/api/doctors")
public class DoctorApiController {
    /**
     * Logger for the DoctorApiController.
     */
    private final Logger logger = LoggerFactory.getLogger(DoctorApiController.class);
    /**
     * Service for handling doctor related operations.
     */
    private final DoctorService doctorService;

    /**
     * GET /api/doctors.
     *
     * @param userDetails The user details of the authenticated user.
     * @return A list of all doctors.
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllDoctors(principal)")
    public ResponseEntity<List<DoctorDto>> getDoctors(@AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("GET /api/doctors");

        final ResponseEntity<List<DoctorDto>> body;

        final UserRole role;
        final Integer doctorId;

        if (userDetails == null) {
            role = UserRole.GUEST;
            doctorId = null;
        } else {
            role = userDetails.getRole();
            doctorId = userDetails.getDoctorId();
        }

        // Fetch all doctors based on the user's role and doctorId
        // admin can see all doctors,
        // doctor can see their own,
        // patient/guest can see all doctors
        final List<DoctorDto> doctors = this.doctorService.getAllDoctors(role, doctorId);

        if (doctors.isEmpty()) {
            body = ResponseEntity.noContent().build(); // 204 No Content
        } else {
            body = ResponseEntity.ok(doctors); // 200 OK
        }

        return body;
    }

    /**
     * GET /api/doctor/{id}.
     *
     * @param docId       The id of the doctor to get.
     * @param userDetails The user details of the authenticated user.
     * @return The doctor with the given id.
     */
    @GetMapping("{id}")
    @PreAuthorize("@authorizationService.canReadDoctor(principal, #docId)")
    public ResponseEntity<DoctorDto> getDoctor(@PathVariable("id") final Integer docId, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("GET /api/doctor");
        return ResponseEntity.ok(
                this.doctorService.getDoctorById(docId, userDetails.getRole())
        );
    }

    /**
     * POST /api/doctor.
     *
     * @param newDocDto The doctor to create.
     * @return The created doctor.
     */
    @PostMapping
    @PreAuthorize("@authorizationService.canCreateDoctor(principal)")
    public ResponseEntity<DoctorDto> createDoctor(@RequestBody @Valid final NewDoctorDto newDocDto) {
        this.logger.info("POST /api/doctor");

        return ResponseEntity.status(HttpStatus.CREATED).body(
                this.doctorService.createDoctor(newDocDto)
        );
    }

    /**
     * PATCH /api/doctor/{id}.
     *
     * @param docId          The id of the doctor to update.
     * @param patchDoctorDto The doctor to update.
     * @param userDetails    The user details of the authenticated user.
     * @return No content.
     */
    @PatchMapping("{id}")
    @PreAuthorize("@authorizationService.canUpdateDoctor(principal, #docId)")
    public ResponseEntity<Void> updateDoctor(@PathVariable("id") final Integer docId,
                                             @RequestBody @Valid final PatchDoctorDto patchDoctorDto,
                                             @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("PATCH /api/doctor");

        // returns 404 if the doctor does not exist
        final Doctor docToUpdate = this.doctorService.getDoctorEntityById(docId, userDetails.getRole());

        this.doctorService.updateDoctor(
                docToUpdate,
                patchDoctorDto
        );

        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/doctor/{id}.
     *
     * @param docId       The id of the doctor to delete.
     * @param userDetails The user details of the authenticated user.
     * @return No content.
     */
    @DeleteMapping("{id}")
    @PreAuthorize("@authorizationService.canDeleteDoctor(principal, #docId)")
    public ResponseEntity<Void> deleteDoctor(@PathVariable("id") final Integer docId, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("DELETE /api/doctor");

        this.doctorService.deleteDoctor(
                this.doctorService.getDoctorEntityById(docId, userDetails.getRole())
        );

        return ResponseEntity.noContent().build();
    }
}
