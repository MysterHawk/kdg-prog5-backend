package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.DoctorService;
import be.kdg.prog5.hcs.service.PatientService;
import be.kdg.prog5.hcs.service.PrescriptionService;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.NewAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.AppointmentMapper;
import be.kdg.prog5.hcs.service.AppointmentService;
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
 * Controller for the appointments API REST endpoints.
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentApiController.class);
    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentMapper appointmentMapper;

    /**
     * @param appointmentService the service for appointments
     * @param patientService the service for patients
     * @param doctorService the service for doctors
     * @param appointmentMapper the mapper for appointments
     */
    public AppointmentApiController(final AppointmentService appointmentService,
                                    final PatientService patientService,
                                    final DoctorService doctorService,
                                    final AppointmentMapper appointmentMapper) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentMapper = appointmentMapper;
    }


    /**
     * GET /api/appointments
     *
     * @param searchTerm the search term to filter the appointments
     * @param userDetails the user details of the authenticated user
     * @return the list of appointments
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllAppointments(principal)")
    public ResponseEntity<List<AppointmentDto>> getAllAppointments(
            @RequestParam(value = "searchTerm", required = false, defaultValue = "") final String searchTerm,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Called restApi to fetch all appointments");

        final List<AppointmentDto> appointments = this.appointmentService
                .searchAppointments(
                        searchTerm,
                        userDetails.getRole(),
                        userDetails.getDoctor_id(),
                        userDetails.getPatient_id()
                ).stream()
                .map(this.appointmentMapper::toAppointmentDto)
                .toList();

        this.LOGGER.info("Found {} appointments", appointments.size());
        this.LOGGER.debug("Appointments {}", appointments);

        if (appointments.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204 No Content
        }

        return ResponseEntity.ok(appointments); // 200 OK
    }

    /**
     * GET /api/appointments/{id}
     *
     * @param id the id of the appointment to fetch
     * @param userDetails the user details of the authenticated user
     * @return the appointment with the given id
     */
    @GetMapping("/{id}")
    @PreAuthorize("@authorizationService.canReadAppointment(principal, #id)")
    public ResponseEntity<AppointmentDto> getAppointmentById(@PathVariable("id") final Integer id, @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Called restApi to fetch appointment with id {}", id);
        return ResponseEntity.ok(
                this.appointmentMapper.toAppointmentDto(
                        this.appointmentService.getAppointmentById(
                                id,
                                userDetails.getRole(),
                                userDetails.getDoctor_id(),
                                userDetails.getPatient_id()
                        )
                )
        ); // 200 OK
    }

    /**
     * DELETE /api/appointments/{id}
     *
     * @param id the id of the appointment to delete
     * @param userDetails the user details of the authenticated user
     * @return a response entity with no content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@authorizationService.canDeleteAppointment(principal, #id)")
    public ResponseEntity<Void> deleteAppointment(@PathVariable("id") final Integer id,
                                                  @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Called restApi to delete appointment with id {}", id);
        this.appointmentService.deleteAppointment(
                this.appointmentService.getAppointmentById(
                        id,
                        userDetails.getRole(),
                        userDetails.getDoctor_id(),
                        userDetails.getPatient_id()
                )
        );
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    /**
     * POST /api/appointments
     *
     * @param newAppointmentDto the new appointment to create
     * @param userDetails the user details of the authenticated user
     * @return a response entity with the created appointment
     */
    @PostMapping
    @PreAuthorize("@authorizationService.canCreateAppointment(principal)")
    public ResponseEntity<AppointmentDto> createAppointment(
            @RequestBody @Valid final NewAppointmentDto newAppointmentDto,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Called restApi to create appointment {}", newAppointmentDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                this.appointmentMapper.toAppointmentDto(
                        this.appointmentService.createAppointment(
                                this.appointmentMapper.newDtoToAppointment(
                                        newAppointmentDto,
                                        this.doctorService,
                                        this.patientService,
                                        userDetails.getRole()
                                )
                        )
                )
        ); // 201 Created
    }

    /**
     * PATCH /api/appointments/{id}
     *
     * @param id the id of the appointment to update
     * @param patchAppointmentDto the appointment to update
     * @param userDetails the user details of the authenticated user
     * @return a response entity with no content
     */
    @PatchMapping("/{id}")
    @PreAuthorize("@authorizationService.canUpdateAppointment(principal, #id)")
    public ResponseEntity<Void> updateAppointment(
            @PathVariable("id") final Integer id,
            @RequestBody @Valid final PatchAppointmentDto patchAppointmentDto,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Called restApi to update appointment with id {} and data {}", id, patchAppointmentDto);

        this.appointmentService.updateAppointment(
                this.appointmentService.getAppointmentById(
                        id,
                        userDetails.getRole(),
                        userDetails.getDoctor_id(),
                        userDetails.getPatient_id()
                ),
                this.appointmentMapper.patchDtoToAppointment(
                        patchAppointmentDto,
                        this.doctorService,
                        this.patientService,
                        userDetails.getRole()
                )
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
