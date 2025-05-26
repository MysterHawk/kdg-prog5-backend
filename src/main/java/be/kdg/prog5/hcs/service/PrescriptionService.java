package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.security.SecurityUtils;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {
    private final Logger LOGGER = LoggerFactory.getLogger(PrescriptionService.class);
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(final PrescriptionRepository prescriptionRepository, final AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    private Optional<Prescription> exists(final Prescription prescription) {
        return prescriptionRepository.findByAppointmentAndPrescriptionTypeAndQuantityAndNameAndDescription(
                prescription.getAppointment(),
                prescription.getPrescriptionType(),
                prescription.getQuantity(),
                prescription.getName(),
                prescription.getDescription()
        );
    }

    public Prescription createPrescription(final Prescription prescription) throws ConflictException {
        LOGGER.info("Adding prescription: {}", prescription);

        // check if the prescription already exists for the same appointment
        this.exists(prescription).ifPresent(d -> {
            throw ConflictException.forPrescription();
        });

        return prescriptionRepository.save(prescription);
    }

    public Prescription getPrescriptionById(final Integer id) throws NotFoundException {
        LOGGER.info("Getting prescription by id: {}", id);
        return prescriptionRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.error("Prescription not found with id: {}", id);
                    return NotFoundException.forPrescription(id);
                });
    }


    @Named("prescriptionsIdsToPrescriptions")
    public List<Prescription> mapPrescriptionIds(final List<Integer> ids) throws NotFoundException {
        if (ids == null || ids.isEmpty()) {
            LOGGER.info("Prescription IDs list is null or empty");
            return new ArrayList<>();
        }

        LOGGER.info("Mapping prescription IDs: {}", ids);
        return ids.stream()
                .map(id -> {
                    LOGGER.info("Looking up prescription with ID: {}", id);
                    try {
                        return this.getPrescriptionById(id);
                    } catch (NotFoundException e) {
                        LOGGER.error("Prescription not found with ID: {}", id, e);
                        throw e; // Re-throw to ensure it propagates
                    }
                })
                .collect(Collectors.toList());
    }

    public void deletePrescription(final Integer id) throws AccessDeniedException {
        LOGGER.info("Deleting prescription with id: {}", id);

        final Prescription prescription = getPrescriptionById(id);

        // fetch user details from the security context
        final CustomUser userDetails = SecurityUtils.getCurrentUser().orElseThrow(
                () -> new AccessDeniedException("You are not logged in, you can't access this resource. Please login first.")
        );

        // if the user is a doctor, check the doctor of the appointment that owns the prescription
        // in that case, he can only delete the appointment if he is the doctor of the appointment
        if(userDetails.isDoctor() && !prescription.getAppointment().getDoctor().getId().equals(userDetails.getDoctor_id())){
            throw new AccessDeniedException("You are not allowed to delete this prescription.");
        }

        prescriptionRepository.delete(prescription);
    }

    public void updatePrescription(final int id, final Prescription data) throws ConflictException, NotFoundException, AccessDeniedException {
        LOGGER.info("Updating prescription: {}", data);
        final Prescription prescription = getPrescriptionById(id);

        // check if another prescription with the same data already exists
        this.exists(data).ifPresent(p -> {
            if (p.getId() != id) {
                throw ConflictException.forPrescription();
            }
        });

        // fetch user details from the security context
        final CustomUser userDetails = SecurityUtils.getCurrentUser().orElseThrow(
                () -> new AccessDeniedException("You are not logged in, you can't access this resource. Please login first.")
        );

        // if the user is a doctor, check the doctor of the appointment that owns the prescription
        // in that case, he can only delete the appointment if he is the doctor of the appointment
        if(userDetails.isDoctor() && !prescription.getAppointment().getDoctor().getId().equals(userDetails.getDoctor_id())){
            throw new AccessDeniedException("You are not allowed to delete this prescription.");
        }


        // override the data
        prescription.setName(data.getName());
        prescription.setQuantity(data.getQuantity());
        prescription.setDescription(data.getDescription());
        prescription.setPrescriptionType(data.getPrescriptionType());

        if (data.getAppointment() != null) {
            int appointmentId = data.getAppointment().getId();
            Appointment realAppointment = appointmentRepository.findById(appointmentId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
            prescription.setAppointment(realAppointment);
        }

        prescriptionRepository.save(prescription);
    }

}
