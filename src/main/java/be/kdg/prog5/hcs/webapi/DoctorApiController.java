package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.DoctorDto;
import be.kdg.prog5.hcs.webapi.dto.PatchDoctorDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.DoctorMapper;
import be.kdg.prog5.hcs.service.DoctorService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 *  Controller for the Doctor API REST endpoints.
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorApiController {
    private final Logger logger = LoggerFactory.getLogger(DoctorApiController.class);
    private final DoctorService doctorService;
    private final DoctorMapper doctorMapper;

    /**
     * @param doctorService The service to use for doctor related operations.
     * @param doctorMapper  The mapper to use for mapping between DTOs and domain objects.
     */
    public DoctorApiController(final DoctorService doctorService, final DoctorMapper doctorMapper) {
        this.doctorService = doctorService;
        this.doctorMapper = doctorMapper;
    }

    /**
     * GET /api/doctors
     *
     * @param userDetails The user details of the authenticated user.
     * @return A list of all doctors.
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllDoctors(principal)")
    public ResponseEntity<List<DoctorDto>> getDoctors(@AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("GET /api/doctors");

        final UserRole role;
        final Integer doctorId;

        if (userDetails == null) {
            role = UserRole.GUEST;
            doctorId = null;
        } else {
            role = userDetails.getRole();
            doctorId = userDetails.getDoctor_id();
        }

        final List<DoctorDto> doctors = this.doctorService
                .getAllDoctors(
                        role,
                        doctorId
                ).stream()
                .map(this.doctorMapper::toDoctorDto)
                .toList();

        if (doctors.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204 No Content
        }

        return ResponseEntity.ok(doctors); // 200 OK
    }

    /**
     * GET /api/doctor/{id}
     *
     * @param id The id of the doctor to get.
     * @param userDetails The user details of the authenticated user.
     * @return The doctor with the given id.
     */
    @GetMapping("{id}")
    @PreAuthorize("@authorizationService.canReadDoctor(principal, #id)")
    public ResponseEntity<DoctorDto> getDoctor(@PathVariable final Integer id, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("GET /api/doctor");
        return ResponseEntity.ok(
                this.doctorMapper.toDoctorDto(
                        this.doctorService.getDoctorById(id, userDetails.getRole())
                )
        );
    }

    /**
     * POST /api/doctor
     *
     * @param doctorDto The doctor to create.
     * @return The created doctor.
     */
    @PostMapping
    @PreAuthorize("@authorizationService.canCreateDoctor(principal)")
    public ResponseEntity<DoctorDto> createDoctor(@RequestBody @Valid final DoctorDto doctorDto) {
        this.logger.info("POST /api/doctor");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                this.doctorMapper.toDoctorDto(
                        this.doctorService.createDoctor(
                                this.doctorMapper.toDoctor(doctorDto)
                        )
                )
        );
    }

    /**
     * PATCH /api/doctor/{id}
     *
     * @param id The id of the doctor to update.
     * @param patchDoctorDto The doctor to update.
     * @param userDetails The user details of the authenticated user.
     * @return No content.
     */
    @PatchMapping("{id}")
    @PreAuthorize("@authorizationService.canUpdateDoctor(principal, #id)")
    public ResponseEntity<Void> updateDoctor(@PathVariable final Integer id,
                                             @RequestBody @Valid final PatchDoctorDto patchDoctorDto,
                                             @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("PATCH /api/doctor");

        this.doctorService.updateDoctor(
                this.doctorService.getDoctorById(id, userDetails.getRole()),
                this.doctorMapper.patchDtoToDoctor(patchDoctorDto)
        );

        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/doctor/{id}
     *
     * @param id The id of the doctor to delete.
     * @param userDetails The user details of the authenticated user.
     * @return No content.
     */
    @DeleteMapping("{id}")
    @PreAuthorize("@authorizationService.canDeleteDoctor(principal, #id)")
    public ResponseEntity<Void> deleteDoctor(@PathVariable final Integer id, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("DELETE /api/doctor");

        this.doctorService.deleteDoctor(
                this.doctorService.getDoctorById(id, userDetails.getRole()
                )
        );

        return ResponseEntity.noContent().build();
    }
}
