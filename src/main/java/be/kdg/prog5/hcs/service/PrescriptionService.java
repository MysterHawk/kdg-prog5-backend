package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

/**
 * Service class for managing prescriptions.
 */
@Service
@Validated
@AllArgsConstructor
@SuppressWarnings("PMD.CommentSize")
public class PrescriptionService {
    /**
     * Logger for the PrescriptionService
     */
    private final Logger logger = LoggerFactory.getLogger(PrescriptionService.class);
    /**
     * Repository for prescriptions.
     */
    private final PrescriptionRepository presRepo;
    /**
     * Repository for appointments.
     */
    private final AppointmentRepository appRepo;

    /**
     * Checks if a prescription already exists in the database.
     *
     * @param prescription - prescription to check
     * @return optional prescription if it exists
     */
    private Optional<Prescription> exists(@NotNull final Prescription prescription) {
        return this.presRepo.findByAppointmentAndPrescriptionTypeAndQuantityAndNameAndDescription(
                prescription.getAppointment(),
                prescription.getPrescriptionType(),
                prescription.getQuantity(),
                prescription.getName(),
                prescription.getDescription()
        );
    }

    /**
     * Checks if a prescription already exists in the database (for a new prescription).
     *
     * @param prescription - prescription to check
     * @throws ConflictException - if the prescription already exists
     */
    private void checkDuplicateNewPrescription(@NotNull final Prescription prescription) {
        this.exists(prescription).ifPresent(d -> {
            throw ConflictException.forPrescription();
        });
    }

    /**
     * Creates a new prescription.
     *
     * @param prescription - prescription to create
     * @return created prescription
     */
    public Prescription createPrescription(@NotNull final Prescription prescription) {
        this.logger.info("Adding prescription: {}", prescription);

        // check if the prescription already exists for the same appointment
        this.checkDuplicateNewPrescription(prescription);

        return this.presRepo.save(prescription);
    }

    /**
     * Gets a prescription by id.
     *
     * @param presId - id of the prescription to get
     * @param role   - role of the user requesting the prescription
     * @return prescription with the given id
     */
    public Prescription getPrescriptionById(@NotNull final Integer presId, @NotNull final UserRole role) {
        this.logger.info("Getting prescription by id: {}", presId);
        return this.getPrescriptionByRole(presId, role);
    }

    /**
     * Gets a prescription by id and role.
     *
     * @param presId - id of the prescription to get
     * @param role   - role of the user requesting the prescription
     * @return prescription with the given id
     * @throws NotFoundException        - if the prescription is not found
     * @throws IllegalArgumentException - if the user role is not authorized to get the prescription
     */
    private Prescription getPrescriptionByRole(@NotNull final Integer presId, @NotNull final UserRole role) {
        if (role.isAdmin() || role.isDoctor() || role.isPatient()) {
            return this.presRepo.findById(presId)
                    .orElseThrow(() -> {
                        this.logger.error("Prescription not found with id: {}", presId);
                        return NotFoundException.forPrescription(presId);
                    });
        } else {
            this.logger.error("User role is not authorized to get prescription by id: {}", presId);
            throw new IllegalArgumentException("User role is not authorized");
        }
    }

    /**
     * Deletes a prescription.
     *
     * @param prescription - prescription to delete
     */
    public void deletePrescription(@NotNull final Prescription prescription) {
        this.logger.info("Deleting prescription: {}", prescription);
        this.presRepo.delete(prescription);
    }

    /**
     * Checks if a prescription with the same data already exists (update prescription).
     *
     * @param prescription - prescription to check for duplicates
     * @throws ConflictException - if a prescription with the same data already exists
     */
    private void checkDuplicateExistingPrescription(@NotNull final Prescription prescription) {
        this.exists(prescription).ifPresent(p -> {
            if (!p.getId().equals(prescription.getId())) {
                throw ConflictException.forPrescription();
            }
        });
    }

    /**
     * Updates a prescription.
     *
     * @param oldPres     - prescription to update
     * @param updatedPres - updated prescription data
     */
    public void updatePrescription(@NotNull final Prescription oldPres, @NotNull final Prescription updatedPres) {
        this.logger.info("Updating prescription: {}", updatedPres);

        // check if another prescription with the same data already exists
        this.checkDuplicateExistingPrescription(updatedPres);

        // override the data
        oldPres.setName(updatedPres.getName());
        oldPres.setQuantity(updatedPres.getQuantity());
        oldPres.setDescription(updatedPres.getDescription());
        oldPres.setPrescriptionType(updatedPres.getPrescriptionType());

        if (updatedPres.getAppointment() != null) {
            final int appointmentId = updatedPres.getAppointment().getId();
            final Appointment realAppointment = this.appRepo.findById(appointmentId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
            oldPres.setAppointment(realAppointment);
        }

        this.presRepo.save(oldPres);
    }

}
