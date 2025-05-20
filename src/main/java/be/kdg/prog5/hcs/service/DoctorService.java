package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.dto.DoctorDto;
import be.kdg.prog5.hcs.dto.mapper.DoctorMapper;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DoctorService {
    private final Logger LOGGER = LoggerFactory.getLogger(DoctorService.class);
    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }
    public List<Doctor> getAllDoctors() {
        LOGGER.info("Getting all doctors");
        final List<Doctor> allDoctors = doctorRepository.findAll();
        LOGGER.info("Found {} doctors", allDoctors.size());
        LOGGER.debug("Found {} doctors", allDoctors);
        return allDoctors;
    }

    @Named("doctorIdToDoctor")
    public Doctor getDoctorById(int id) {
        LOGGER.info("Getting doctor with id {}", id);
        final Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> NotFoundException.forDoctor(id));
        LOGGER.debug("Found doctor {}", doctor);
        return doctor;
    }

    public Doctor createDoctor(Doctor doctor) {
        LOGGER.info("Creating doctor {}", doctor);
        return doctorRepository.save(doctor);
    }
}
