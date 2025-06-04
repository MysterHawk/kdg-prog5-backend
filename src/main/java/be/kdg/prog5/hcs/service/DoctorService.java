package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.security.UserService;
import jakarta.validation.constraints.NotNull;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.print.Doc;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
@Validated
public class DoctorService {
    private final Logger LOGGER = LoggerFactory.getLogger(DoctorService.class);
    private final DoctorRepository doctorRepository;
    private final UserService userService;

    public DoctorService(final DoctorRepository doctorRepository, final UserService userService) {
        this.doctorRepository = doctorRepository;
        this.userService = userService;
    }

    private Optional<Doctor> getDoctorByEmail(@NotNull final String email) {
        return doctorRepository.findByEmail(email);
    }

    public List<Doctor> getAllDoctors(@NotNull final UserRole role, final Integer doctorId) {
        LOGGER.info("Getting all doctors");
        final List<Doctor> doctors = getDoctorsByRole(role, doctorId);

        LOGGER.info("Found {} doctors", doctors.size());
        LOGGER.debug("Found doctors: {}", doctors);

        return doctors;
    }

    private List<Doctor> getDoctorsByRole(final UserRole role, final Integer doctorId) throws IllegalArgumentException {
        if (role != null && role.isDoctor()) {
            if (doctorId == null)
                throw new IllegalArgumentException("doctorId cannot be null");
            // If current user is a doctor, return only their own record
            return Collections.singletonList(getDoctorById(doctorId, role));
        } else {
            // Otherwise, return all doctors
            return doctorRepository.findAll();
        }
    }

    public Doctor getDoctorById(@NotNull final Integer id, @NotNull final UserRole role) {
        LOGGER.info("Getting doctor with id {}", id);
        final Doctor doctor = getDoctorByRole(id, role);
        LOGGER.debug("Found doctor {}", doctor);
        return doctor;
    }

    private Doctor getDoctorByRole(@NotNull final Integer id, @NotNull final UserRole role) throws NotFoundException, IllegalArgumentException {
        if (role.isPatient() || role.isDoctor() || role.isAdmin()) {
            return doctorRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getDoctorById");
        }
    }

    private void checkEmailConflictNewDoctor(@NotNull final String email) throws ConflictException {
         // Check if the email is already in use in case throw an error
        this.getDoctorByEmail(email).ifPresent(d -> {
            throw ConflictException.forDoctorEmail(email);
        });
    }

    public Doctor createDoctor(@NotNull final Doctor doctor){
        LOGGER.info("Creating doctor {}", doctor);

        // Check if the email is already in use in case throw an error
        checkEmailConflictNewDoctor(doctor.getEmail());

        return doctorRepository.save(doctor);
    }

    private <T> void updateIfChanged(@NotNull final Supplier<T> getter, @NotNull final Consumer<T> setter, @NotNull final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    private void checkEmailConflictExistingDoctor(@NotNull final Integer id, @NotNull final String email) throws ConflictException {
        // Check if the email is already in use in case throw an error
        this.getDoctorByEmail(email).ifPresent(d -> {
            if (!d.getId().equals(id)) {
                throw ConflictException.forDoctorEmail(email);
            }
        });
    }

    public void updateDoctor(@NotNull final Doctor oldDoctor, @NotNull final Doctor updatedDoctor) throws AccessDeniedException {
        LOGGER.info("Updating doctor with id {}", oldDoctor.getId());

        // Check if the email is already in use in case throw an error
        checkEmailConflictExistingDoctor(oldDoctor.getId(), updatedDoctor.getEmail());

        // Update fields if they are different from the current ones
        updateIfChanged(oldDoctor::getName, oldDoctor::setName, updatedDoctor.getName());
        updateIfChanged(oldDoctor::getSurname, oldDoctor::setSurname, updatedDoctor.getSurname());
        updateIfChanged(oldDoctor::getEmail, oldDoctor::setEmail, updatedDoctor.getEmail());
        updateIfChanged(oldDoctor::getBirthDate, oldDoctor::setBirthDate, updatedDoctor.getBirthDate());
        updateIfChanged(oldDoctor::getGender, oldDoctor::setGender, updatedDoctor.getGender());

        doctorRepository.save(oldDoctor);

    }

    // admin only other users can't touch this
    public void deleteDoctor(@NotNull final Doctor doctor){
        LOGGER.info("Deleting doctor {}", doctor);

        // Delete the associated user if it exists
        userService.deleteDoctor(doctor);

        doctorRepository.delete(doctor);
    }
}
