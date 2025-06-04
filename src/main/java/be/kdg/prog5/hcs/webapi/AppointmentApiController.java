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

@RestController
@RequestMapping("/api/appointments")
public class AppointmentApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentApiController.class);
    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final PrescriptionService prescriptionService;
    private final AppointmentMapper appointmentMapper;

    public AppointmentApiController(final AppointmentService appointmentService,
                                    final PatientService patientService,
                                    final DoctorService doctorService,
                                    final PrescriptionService prescriptionService,
                                    final AppointmentMapper appointmentMapper) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.prescriptionService = prescriptionService;
        this.appointmentMapper = appointmentMapper;
    }


    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllAppointments(principal)")
    public ResponseEntity<List<AppointmentDto>> getAllAppointments(
            @RequestParam(value = "searchTerm", required = false, defaultValue = "") final String searchTerm,
            @AuthenticationPrincipal CustomUser userDetails) {
        LOGGER.info("Called restApi to fetch all appointments");

        final List<AppointmentDto> appointments = appointmentService
                .searchAppointments(
                        searchTerm,
                        userDetails.getRole(),
                        userDetails.getDoctor_id(),
                        userDetails.getPatient_id()
                ).stream()
                .map(appointmentMapper::toAppointmentDto)
                .toList();

        LOGGER.info("Found {} appointments", appointments.size());
        LOGGER.debug("Appointments {}", appointments);

        if (appointments.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204 No Content
        }

        return ResponseEntity.ok(appointments); // 200 OK
    }

    @GetMapping("/{id}")
    @PreAuthorize("@authorizationService.canReadAppointment(principal, #id)")
    public ResponseEntity<AppointmentDto> getAppointmentById(@PathVariable("id") final Integer id, @AuthenticationPrincipal final CustomUser userDetails) {
        LOGGER.info("Called restApi to fetch appointment with id {}", id);
        return ResponseEntity.ok(
                appointmentMapper.toAppointmentDto(
                        appointmentService.getAppointmentById(
                                id,
                                userDetails.getRole(),
                                userDetails.getDoctor_id(),
                                userDetails.getPatient_id()
                        )
                )
        ); // 200 OK
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@authorizationService.canDeleteAppointment(principal, #id)")
    public ResponseEntity<Void> deleteAppointment(@PathVariable("id") final Integer id,
                                                  @AuthenticationPrincipal CustomUser userDetails) {
        LOGGER.info("Called restApi to delete appointment with id {}", id);
        appointmentService.deleteAppointment(
                appointmentService.getAppointmentById(
                        id,
                        userDetails.getRole(),
                        userDetails.getDoctor_id(),
                        userDetails.getPatient_id()
                )
        );
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @PostMapping
    @PreAuthorize("@authorizationService.canCreateAppointment(principal)")
    public ResponseEntity<AppointmentDto> createAppointment(
            @RequestBody @Valid final NewAppointmentDto newAppointmentDto,
            @AuthenticationPrincipal CustomUser userDetails) {
        LOGGER.info("Called restApi to create appointment {}", newAppointmentDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                appointmentMapper.toAppointmentDto(
                        appointmentService.createAppointment(
                                appointmentMapper.newDtoToAppointment(
                                        newAppointmentDto,
                                        doctorService,
                                        patientService,
                                        prescriptionService,
                                        userDetails.getRole()
                                )
                        )
                )
        ); // 201 Created
    }

    @PatchMapping("/{id}")
    @PreAuthorize("@authorizationService.canUpdateAppointment(principal, #id)")
    public ResponseEntity<Void> updateAppointment(
            @PathVariable("id") final Integer id,
            @RequestBody @Valid final PatchAppointmentDto patchAppointmentDto,
            @AuthenticationPrincipal CustomUser userDetails) {
        LOGGER.info("Called restApi to update appointment with id {} and data {}", id, patchAppointmentDto);

        appointmentService.updateAppointment(
                appointmentService.getAppointmentById(
                        id,
                        userDetails.getRole(),
                        userDetails.getDoctor_id(),
                        userDetails.getPatient_id()
                ),
                appointmentMapper.patchDtoToAppointment(
                        patchAppointmentDto,
                        doctorService,
                        patientService,
                        prescriptionService,
                        userDetails.getRole()
                )
        );

        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
