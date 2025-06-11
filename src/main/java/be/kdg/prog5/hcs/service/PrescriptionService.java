package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

/**
 *  Service class for managing prescriptions.
 */
@Service
@Validated
public class PrescriptionService {
    private final Logger logger = LoggerFactory.getLogger(PrescriptionService.class);
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    /**
     * @param prescriptionRepository - repository for prescriptions
     * @param appointmentRepository - repository for appointments
     */
    public PrescriptionService(final PrescriptionRepository prescriptionRepository, final AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Checks if a prescription already exists in the database.
     *
     * @param prescription - prescription to check
     * @return optional prescription if it exists
     */
    private Optional<Prescription> exists(@NotNull final Prescription prescription){
        return this.prescriptionRepository.findByAppointmentAndPrescriptionTypeAndQuantityAndNameAndDescription(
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
    private void checkDuplicateNewPrescription(@NotNull final Prescription prescription) throws ConflictException{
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

        return this.prescriptionRepository.save(prescription);
    }

    /**
     * Gets a prescription by id.
     *
     * @param id - id of the prescription to get
     * @param role - role of the user requesting the prescription
     * @return prescription with the given id
     */
    public Prescription getPrescriptionById(@NotNull final Integer id, @NotNull final UserRole role){
        this.logger.info("Getting prescription by id: {}", id);
        return this.getPrescriptionByRole(id, role);
    }

    /**
     * Gets a prescription by id and role.
     *
     * @param id - id of the prescription to get
     * @param role - role of the user requesting the prescription
     * @return prescription with the given id
     * @throws NotFoundException - if the prescription is not found
     * @throws IllegalArgumentException - if the user role is not authorized to get the prescription
     */
    private Prescription getPrescriptionByRole(@NotNull final Integer id, @NotNull final UserRole role) throws NotFoundException, IllegalArgumentException {
        if (role.isAdmin() || role.isDoctor() || role.isPatient()) {
            return this.prescriptionRepository.findById(id)
                    .orElseThrow(() -> {
                        this.logger.error("Prescription not found with id: {}", id);
                        return NotFoundException.forPrescription(id);
                    });
        } else {
            this.logger.error("User role is not authorized to get prescription by id: {}", id);
            throw new IllegalArgumentException("User role is not authorized");
        }
    }

    /**
     * Deletes a prescription.
     *
     * @param prescription - prescription to delete
     */
    public void deletePrescription(@NotNull final Prescription prescription){
        this.logger.info("Deleting prescription: {}", prescription);
        this.prescriptionRepository.delete(prescription);
    }

    /**
     * Checks if a prescription with the same data already exists (update prescription).
     *
     * @param prescription - prescription to check for duplicates
     * @throws ConflictException - if a prescription with the same data already exists
     */
    private void checkDuplicateExistingPrescription(@NotNull final Prescription prescription) throws ConflictException {
        this.exists(prescription).ifPresent(p -> {
            if (!p.getId().equals(prescription.getId())) {
                throw ConflictException.forPrescription();
            }
        });
    }

    /**
     * Updates a prescription.
     * @param oldPrescription - prescription to update
     * @param updatedPrescription - updated prescription data
     */
    public void updatePrescription(@NotNull final Prescription oldPrescription, @NotNull final Prescription updatedPrescription) {
        this.logger.info("Updating prescription: {}", updatedPrescription);

        // check if another prescription with the same data already exists
        this.checkDuplicateExistingPrescription(updatedPrescription);

        // override the data
        oldPrescription.setName(updatedPrescription.getName());
        oldPrescription.setQuantity(updatedPrescription.getQuantity());
        oldPrescription.setDescription(updatedPrescription.getDescription());
        oldPrescription.setPrescriptionType(updatedPrescription.getPrescriptionType());

        if (updatedPrescription.getAppointment() != null) {
            final int appointmentId = updatedPrescription.getAppointment().getId();
            final Appointment realAppointment = this.appointmentRepository.findById(appointmentId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
            oldPrescription.setAppointment(realAppointment);
        }

        this.prescriptionRepository.save(oldPrescription);
    }

}
