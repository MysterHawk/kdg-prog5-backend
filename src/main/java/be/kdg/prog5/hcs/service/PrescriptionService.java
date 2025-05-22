package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {
    private final Logger LOGGER = LoggerFactory.getLogger(PrescriptionService.class);
    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    private Optional<Prescription> exists(Prescription prescription){
        return prescriptionRepository.findByAppointmentAndPrescriptionTypeAndQuantityAndNameAndDescription(
                prescription.getAppointment(),
                prescription.getPrescriptionType(),
                prescription.getQuantity(),
                prescription.getName(),
                prescription.getDescription()
        );
    }

    public Prescription createPrescription(Prescription prescription) throws ConflictException {
        LOGGER.info("Adding prescription: {}", prescription);

        // check if the prescription already exists for the same appointment
        this.exists(prescription).ifPresent(d -> {
            throw ConflictException.forPrescription();
        });

        return prescriptionRepository.save(prescription);
    }

    public Prescription getPrescriptionById(Integer id) throws NotFoundException {
        LOGGER.info("Getting prescription by id: {}", id);
        return prescriptionRepository.findById(id).orElseThrow(() -> NotFoundException.forPrescription(id));
    }


    @Named("prescriptionsIdsToPrescriptions")
    public List<Prescription> mapPrescriptionIds(List<Integer> ids) {
        return ids.stream()
                .map(this::getPrescriptionById)
                .collect(Collectors.toList());
    }

    public void deletePrescription(Prescription prescription) {
        LOGGER.info("Deleting prescription: {}", prescription);
        prescriptionRepository.delete(prescription);
    }

    public void updatePrescription(int id, Prescription data) throws ConflictException {
        LOGGER.info("Updating prescription: {}", data);
        Prescription prescription = getPrescriptionById(id);

        // check if another prescription with the same data already exists
        this.exists(prescription).ifPresent(p -> {
            if(p.getId() != id) {
                throw ConflictException.forPrescription();
            }
        });


        // override the data
        prescription.setName(data.getName());
        prescription.setQuantity(data.getQuantity());
        prescription.setDescription(data.getDescription());
        prescription.setPrescriptionType(data.getPrescriptionType());
        prescription.setAppointment(data.getAppointment());

        prescriptionRepository.save(prescription);
    }

}
