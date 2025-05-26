package be.kdg.prog5.hcs.webapi;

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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorApiController {
    private final Logger LOGGER = LoggerFactory.getLogger(DoctorApiController.class);
    private final DoctorService doctorService;
    private final DoctorMapper doctorMapper;

    public DoctorApiController(final DoctorService doctorService, final DoctorMapper doctorMapper) {
        this.doctorService = doctorService;
        this.doctorMapper = doctorMapper;
    }

    @GetMapping
    // anyone can see the list of doctors, but only admins can see the details and do changes
    public ResponseEntity<List<DoctorDto>> getDoctors() {
        LOGGER.info("GET /api/doctors");

        final List<DoctorDto> doctors = doctorService.getAllDoctors().stream()
                .map(doctorMapper::toDoctorDto)
                .toList();

        if (doctors.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204 No Content
        }

        return ResponseEntity.ok(doctors); // 200 OK
    }

    @GetMapping("{id}")
    // anyone can see the details of a doctor, doctors can see their own details, but only admins can do changes
    public ResponseEntity<DoctorDto> getDoctor(@PathVariable final Integer id) {
        LOGGER.info("GET /api/doctor");
        return ResponseEntity.ok(
                doctorMapper.toDoctorDto(
                        doctorService.getDoctorById(id)
                )
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<DoctorDto> createDoctor(@RequestBody @Valid final DoctorDto doctorDto) {
        LOGGER.info("POST /api/doctor");
        return ResponseEntity.status(HttpStatus.CREATED).body(
                doctorMapper.toDoctorDto(
                        doctorService.createDoctor(
                                doctorMapper.toDoctor(doctorDto)
                        )
                )
        );
    }

    @PatchMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_DOCTOR')")
    public ResponseEntity<Void> updateDoctor(@PathVariable final Integer id, @RequestBody @Valid final PatchDoctorDto patchDoctorDto) {
        LOGGER.info("PATCH /api/doctor");
        doctorService.updateDoctor(id, doctorMapper.patchDtoToDoctor(patchDoctorDto));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteDoctor(@PathVariable final Integer id) {
        LOGGER.info("DELETE /api/doctor");
        doctorService.deleteDoctor(doctorService.getDoctorById(id));
        return ResponseEntity.noContent().build();
    }
}
