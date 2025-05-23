package be.kdg.prog5.hcs.webapi;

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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentApiController.class);
    private final AppointmentService appointmentService;
    private final AppointmentMapper appointmentMapper;

    public AppointmentApiController(final AppointmentService appointmentService, final AppointmentMapper appointmentMapper) {
        this.appointmentService = appointmentService;
        this.appointmentMapper = appointmentMapper;
    }


    @GetMapping
    // the security checks to see if the user is allowed to access the appointments are done in the service layer
    public ResponseEntity<List<AppointmentDto>> getAllAppointments(@RequestParam(value = "searchTerm", required = false, defaultValue = "") final String searchTerm) {
        LOGGER.info("Called restApi to fetch all appointments");

        final List<AppointmentDto> appointments = appointmentService.searchAppointments(searchTerm)
                .stream()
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
    // the security checks to see if the user is allowed to access the appointment are done in the service layer
    public ResponseEntity<AppointmentDto> getAppointmentById(@PathVariable("id") final Integer id) {
        LOGGER.info("Called restApi to fetch appointment with id {}", id);
        return ResponseEntity.ok(
                appointmentMapper.toAppointmentDto(
                        appointmentService.getAppointmentById(id)
                )
        ); // 200 OK
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<Void> deleteAppointment(@PathVariable("id") final Integer id) {
        LOGGER.info("Called restApi to delete appointment with id {}", id);
        appointmentService.deleteAppointment(appointmentService.getAppointmentById(id));
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @PostMapping
    // everyone can make an appointment, but only the admin and the doctor can update it and add prescriptions
    public ResponseEntity<AppointmentDto> createAppointment(@RequestBody @Valid final NewAppointmentDto newAppointmentDto) {
        LOGGER.info("Called restApi to create appointment {}", newAppointmentDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                appointmentMapper.toAppointmentDto(
                        appointmentService.createAppointment(
                                appointmentMapper.newDtoToAppointment(newAppointmentDto)
                        )
                )
        ); // 201 Created
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<Void> updateAppointment(@PathVariable("id") final Integer id, @RequestBody @Valid final PatchAppointmentDto patchAppointmentDto) {
        LOGGER.info("Called restApi to update appointment with id {} and data {}", id, patchAppointmentDto);

        appointmentService.updateAppointment(id, appointmentMapper.patchDtoToAppointment(patchAppointmentDto));

        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
