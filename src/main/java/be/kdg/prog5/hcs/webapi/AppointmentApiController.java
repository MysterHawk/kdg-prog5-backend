package be.kdg.prog5.hcs.webapi;

import java.util.List;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.webapi.dto.AdminNewAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.DoctorNewAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatientNewAppointmentDto;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for the appointments API REST endpoints.
 */
@RestController
@AllArgsConstructor
@RequestMapping("/api/appointments")
public class AppointmentApiController {
    /**
     * Logger for the AppointmentApiController.
     */
    private final Logger logger = LoggerFactory.getLogger(AppointmentApiController.class);
    /**
     * Service for handling appointment-related operations.
     */
    private final AppointmentService appService;

    /**
     * GET /api/appointments/client.
     *
     * @param searchTerm the search term to filter the appointments
     * @return the list of appointments for the client
     */
    @GetMapping("/client")
    @CrossOrigin(origins = "http://localhost:8080")
    public ResponseEntity<List<AppointmentDto>> getAllAppointmentsForClient(
            @RequestParam(value = "searchTerm", required = false, defaultValue = "") final String searchTerm) {
        final ResponseEntity<List<AppointmentDto>> body;

        final List<AppointmentDto> appointments = this.appService
                .searchAppointments(
                        searchTerm,
                        UserRole.ADMIN,
                        0,
                        0
                );

        if (appointments.isEmpty()) {
            body = ResponseEntity.noContent().build(); // 204 No Content
        } else {
            body = ResponseEntity.ok(appointments); // 200 OK
        }

        return body;
    }

    /**
     * GET /api/appointments.
     *
     * @param searchTerm  the search term to filter the appointments
     * @param userDetails the user details of the authenticated user
     * @return the list of appointments
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllAppointments(principal)")
    public ResponseEntity<List<AppointmentDto>> getAllAppointments(
            @RequestParam(value = "searchTerm", required = false, defaultValue = "") final String searchTerm,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Called restApi to fetch all appointments");

        final ResponseEntity<List<AppointmentDto>> body;

        final List<AppointmentDto> appointments = this.appService
                .searchAppointments(
                        searchTerm,
                        userDetails.getRole(),
                        userDetails.getDoctorId(),
                        userDetails.getPatientId()
                );

        this.logger.info("Found {} appointments", appointments.size());
        this.logger.debug("Appointments {}", appointments);

        if (appointments.isEmpty()) {
            body = ResponseEntity.noContent().build(); // 204 No Content
        } else {
            body = ResponseEntity.ok(appointments); // 200 OK
        }

        return body;
    }

    /**
     * GET /api/appointments/{id}.
     *
     * @param appId       the id of the appointment to fetch
     * @param userDetails the user details of the authenticated user
     * @return the appointment with the given id
     */
    @GetMapping("/{id}")
    @PreAuthorize("@authorizationService.canReadAppointment(principal, #appId)")
    public ResponseEntity<AppointmentDto> getAppointmentById(@PathVariable("id") final Integer appId, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Called restApi to fetch appointment with id {}", appId);
        return ResponseEntity.ok(
                this.appService.getAppointmentById(
                        appId,
                        userDetails.getRole(),
                        userDetails.getDoctorId(),
                        userDetails.getPatientId()
                )
        ); // 200 OK
    }

    /**
     * DELETE /api/appointments/{id}.
     *
     * @param appId       the id of the appointment to delete
     * @param userDetails the user details of the authenticated user
     * @return a response entity with no content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@authorizationService.canDeleteAppointment(principal, #appId)")
    public ResponseEntity<Void> deleteAppointment(@PathVariable("id") final Integer appId,
                                                  @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Called restApi to delete appointment with id {}", appId);
        this.appService.deleteAppointment(
                this.appService.getAppointmentEntityById(
                        appId,
                        userDetails.getRole(),
                        userDetails.getDoctorId(),
                        userDetails.getPatientId()
                )
        );
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    /**
     * POST /api/appointments/doctor - Doctor creates appointment for a patient.
     *
     * @param dto         the new appointment to create
     * @param userDetails the authenticated doctor
     * @return a response entity with the created appointment
     */
    @PostMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<AppointmentDto> createAppointmentAsDoctor(
            @RequestBody @Valid final DoctorNewAppointmentDto dto,
            @AuthenticationPrincipal final CustomUser userDetails) {

        this.logger.info("Doctor {} creating appointment {}", userDetails.getDoctorId(), dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.appService.createAppointmentAsDoctor(dto, userDetails.getDoctorId()));
    }

    /**
     * POST /api/appointments/patient - Patient creates appointment with a doctor.
     *
     * @param dto         the new appointment to create
     * @param userDetails the authenticated patient
     * @return a response entity with the created appointment
     */
    @PostMapping("/patient")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<AppointmentDto> createAppointmentAsPatient(
            @RequestBody @Valid final PatientNewAppointmentDto dto,
            @AuthenticationPrincipal final CustomUser userDetails) {

        this.logger.info("Patient {} creating appointment {}", userDetails.getPatientId(), dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.appService.createAppointmentAsPatient(dto, userDetails.getPatientId()));
    }

    /**
     * POST /api/appointments/admin - Admin creates appointment with a patient.
     *
     * @param dto         the new appointment to create
     * @param userDetails the authenticated admin
     * @return a response entity with the created appointment
     */
    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AppointmentDto> createAppointmentAsAdmin(
            @RequestBody @Valid final AdminNewAppointmentDto dto,
            @AuthenticationPrincipal final CustomUser userDetails) {

        this.logger.info("Admin {} creating appointment {}", userDetails.getId(), dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.appService.createAppointmentAsAdmin(dto));
    }

    /**
     * POST /api/appointments/client - Creates an appointment for an external client.
     *
     * @param dto         the new appointment to create
     * @return a response entity with the created appointment
     */
    @PostMapping("/client")
    @CrossOrigin(origins = "http://localhost:8080")
    public ResponseEntity<AppointmentDto> createAppointmentForClient(
            @RequestBody @Valid final AdminNewAppointmentDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.appService.createAppointmentAsAdmin(dto));
    }

    /**
     * PATCH /api/appointments/{id}.
     *
     * @param appId         the id of the appointment to update
     * @param updatedAppDto the appointment to update
     * @param userDetails   the user details of the authenticated user
     * @return a response entity with no content
     */
    @PatchMapping("/{id}")
    @PreAuthorize("@authorizationService.canUpdateAppointment(principal, #appId)")
    public ResponseEntity<Void> updateAppointment(
            @PathVariable("id") final Integer appId,
            @RequestBody @Valid final PatchAppointmentDto updatedAppDto,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Called restApi to update appointment with id {} and data {}", appId, updatedAppDto);

        // returns automatically 404 if appointment not found
        // or if the user does not have permission to access it
        final AppointmentDto appDtoToUpdate = this.appService.getAppointmentById(
                appId,
                userDetails.getRole(),
                userDetails.getDoctorId(),
                userDetails.getPatientId()
        );

        // Update the appointment using the service
        this.appService.updateAppointment(
                appDtoToUpdate,
                updatedAppDto,
                userDetails.getRole()
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
