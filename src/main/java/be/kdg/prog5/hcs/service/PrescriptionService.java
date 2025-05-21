package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import org.mapstruct.Context;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {
    private final Logger LOGGER = LoggerFactory.getLogger(PrescriptionService.class);
    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    public Prescription addPrescription(Prescription prescription) {
        LOGGER.info("Adding prescription: {}", prescription);
        return prescriptionRepository.save(prescription);
    }

    public Prescription getPrescriptionById(Integer id) {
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

    public void updatePrescription(int id, Prescription data) {
        LOGGER.info("Updating prescription: {}", data);
        Prescription prescription = getPrescriptionById(id);

        // override the data
        prescription.setName(data.getName());
        prescription.setQuantity(data.getQuantity());
        prescription.setDescription(data.getDescription());
        prescription.setPrescriptionType(data.getPrescriptionType());
        prescription.setAppointment(data.getAppointment());

        prescriptionRepository.save(prescription);
    }

}
