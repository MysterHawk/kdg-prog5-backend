package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.security.UserService;
import be.kdg.prog5.hcs.utils.UpdateUtils;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing doctors.
 */
@Service
@Validated
@AllArgsConstructor
@SuppressWarnings("PMD.CommentSize")
public class DoctorService {
    /**
     * Logger for the DoctorService
     */
    private final Logger logger = LoggerFactory.getLogger(DoctorService.class);
    /**
     * Repository for doctors.
     */
    private final DoctorRepository docRepo;
    /**
     * Service for users, used to manage doctor-related user accounts.
     */
    private final UserService userService;

    /**
     * Finds a doctor by email.
     *
     * @param email - The email of the doctor.
     * @return The doctor with the given email.
     */
    private Optional<Doctor> getDoctorByEmail(@NotNull final String email) {
        return this.docRepo.findByEmail(email);
    }

    /**
     * Gets all doctors.
     *
     * @param role     - The role of the current user.
     * @param doctorId - The id of the doctor.
     * @return The doctor with the given id.
     */
    public List<Doctor> getAllDoctors(final UserRole role, final Integer doctorId) {
        this.logger.info("Getting all doctors");
        final List<Doctor> doctors = this.getDoctorsByRole(role, doctorId);

        this.logger.info("Found {} doctors", doctors.size());
        this.logger.debug("Found doctors: {}", doctors);

        return doctors;
    }

    /**
     * Gets all doctors by role.
     *
     * @param role     - The role of the current user.
     * @param doctorId - The id of the doctor.
     * @return The doctor with the given id.
     * @throws IllegalArgumentException - If the role is a doctor and the doctorId is null.
     */
    private List<Doctor> getDoctorsByRole(final UserRole role, final Integer doctorId) {
        this.logger.info("Getting all doctors for role {}", role);
        final List<Doctor> result;
        if (role != null && role.isDoctor()) {
            if (doctorId == null) {
                throw new IllegalArgumentException("doctorId cannot be null");
            }
            // If current user is a doctor, return only their own record
            result = Collections.singletonList(this.getDoctorById(doctorId, role));
        } else {
            // Otherwise, return all doctors
            result = this.docRepo.findAll();
        }
        return result;
    }

    /**
     * Gets a doctor by id.
     *
     * @param docId - The id of the doctor.
     * @param role  - The role of the current user.
     * @return The doctor with the given id.
     */
    public Doctor getDoctorById(@NotNull final Integer docId, @NotNull final UserRole role) {
        this.logger.info("Getting doctor with id {}", docId);
        final Doctor doctor = this.getDoctorByRole(docId, role);
        this.logger.debug("Found doctor {}", doctor);
        return doctor;
    }

    /**
     * Gets a doctor by role.
     *
     * @param docId - The id of the doctor.
     * @param role  - The role of the current user.
     * @return The doctor with the given id.
     * @throws NotFoundException        - If the doctor with the given id does not exist.
     * @throws IllegalArgumentException - If the role is not a doctor, patient or admin.
     */
    private Doctor getDoctorByRole(@NotNull final Integer docId, @NotNull final UserRole role) {
        if (role.isPatient() || role.isDoctor() || role.isAdmin()) {
            return this.docRepo.findById(docId).orElseThrow(() -> NotFoundException.forPatient(docId));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getDoctorById");
        }
    }

    /**
     * Checks if the email is already in use (for a new doctor).
     *
     * @param email - The email of the doctor.
     * @throws ConflictException - If the email is already in use.
     */
    private void checkEmailConflictNewDoctor(@NotNull final String email) {
        // Check if the email is already in use in case throw an error
        this.getDoctorByEmail(email).ifPresent(d -> {
            throw ConflictException.forDoctorEmail(email);
        });
    }

    /**
     * Creates a new doctor.
     *
     * @param doctor - The doctor to create.
     * @return The created doctor.
     */
    public Doctor createDoctor(@NotNull final Doctor doctor) {
        this.logger.info("Creating doctor {}", doctor);

        // Check if the email is already in use in case throw an error
        this.checkEmailConflictNewDoctor(doctor.getEmail());

        return this.docRepo.save(doctor);
    }

    /**
     * Checks if the email is already in use (for an existing doctor).
     *
     * @param docId - The id of the doctor.
     * @param email - The email of the doctor.
     * @throws ConflictException - If the email is already in use.
     */
    private void checkEmailConflictExistingDoctor(@NotNull final Integer docId, @NotNull final String email) {
        // Check if the email is already in use in case throw an error
        this.getDoctorByEmail(email).ifPresent(d -> {
            if (!d.getId().equals(docId)) {
                throw ConflictException.forDoctorEmail(email);
            }
        });
    }

    /**
     * Updates a doctor.
     *
     * @param oldDoctor     - The doctor to update.
     * @param updatedDoctor - The updated doctor.
     * @throws AccessDeniedException - If the doctor is not found.
     */
    public void updateDoctor(@NotNull final Doctor oldDoctor, @NotNull final Doctor updatedDoctor) {
        this.logger.info("Updating doctor with id {}", oldDoctor.getId());

        // Check if the email is already in use in case throw an error
        this.checkEmailConflictExistingDoctor(oldDoctor.getId(), updatedDoctor.getEmail());

        // Update fields if they are different from the current ones
        UpdateUtils.updateIfChanged(oldDoctor::getName, oldDoctor::setName, updatedDoctor.getName());
        UpdateUtils.updateIfChanged(oldDoctor::getSurname, oldDoctor::setSurname, updatedDoctor.getSurname());
        UpdateUtils.updateIfChanged(oldDoctor::getEmail, oldDoctor::setEmail, updatedDoctor.getEmail());
        UpdateUtils.updateIfChanged(oldDoctor::getBirthDate, oldDoctor::setBirthDate, updatedDoctor.getBirthDate());
        UpdateUtils.updateIfChanged(oldDoctor::getGender, oldDoctor::setGender, updatedDoctor.getGender());

        this.docRepo.save(oldDoctor);

    }

    /**
     * Deletes a doctor.
     *
     * @param doctor - The doctor to delete.
     */
    // admin only other users can't touch this
    public void deleteDoctor(@NotNull final Doctor doctor) {
        this.logger.info("Deleting doctor {}", doctor);

        // Delete the associated user if it exists
        this.userService.deleteDoctor(doctor);

        this.docRepo.delete(doctor);
    }
}
