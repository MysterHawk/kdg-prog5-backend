package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.dto.DoctorDto;
import be.kdg.prog5.hcs.dto.PatchDoctorDto;
import be.kdg.prog5.hcs.dto.mapper.DoctorMapper;
import be.kdg.prog5.hcs.service.DoctorService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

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

        return ResponseEntity.ok(doctors);
    }

    @GetMapping("{id}")
    // anyone can see the details of a doctor, but only admins can do changes
    public ResponseEntity<DoctorDto> getDoctor(@PathVariable final Integer id) {
        LOGGER.info("GET /api/doctor");
        DoctorDto doctor = doctorMapper.toDoctorDto(doctorService.getDoctorById(id));

        return ResponseEntity.ok(doctor);
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<DoctorDto> createDoctor(@RequestBody @Valid final DoctorDto doctorDto) {
        LOGGER.info("POST /api/doctor");
        DoctorDto doctor = doctorMapper.toDoctorDto(doctorService.createDoctor(doctorMapper.toDoctor(doctorDto)));
        return new ResponseEntity<>(doctor, HttpStatus.CREATED);
    }

    @PatchMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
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
