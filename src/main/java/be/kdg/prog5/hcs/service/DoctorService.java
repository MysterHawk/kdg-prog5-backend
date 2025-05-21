package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.User;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.dto.DoctorDto;
import be.kdg.prog5.hcs.dto.mapper.DoctorMapper;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.repository.UserRepository;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class DoctorService {
    private final Logger LOGGER = LoggerFactory.getLogger(DoctorService.class);
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorService(DoctorRepository doctorRepository, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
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

    private <T> void updateIfChanged(Supplier<T> getter, Consumer<T> setter, T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }
    public void updateDoctor(int id, Doctor data) {
        LOGGER.info("Updating doctor with id {}", id);
        final Doctor doctor = getDoctorById(id);

        // Update fields if they are different from the current ones
        updateIfChanged(doctor::getName, doctor::setName, data.getName());
        updateIfChanged(doctor::getSurname, doctor::setSurname, data.getSurname());
        updateIfChanged(doctor::getEmail, doctor::setEmail, data.getEmail());
        updateIfChanged(doctor::getBirthDate, doctor::setBirthDate, data.getBirthDate());
        updateIfChanged(doctor::getGender, doctor::setGender, data.getGender());

        doctorRepository.save(doctor);
    }

    public void deleteDoctor(Doctor doctor){
        LOGGER.info("Deleting doctor {}", doctor);

        // Delete the associated user if it exists
        User user = userRepository.findByDoctorId(doctor.getId());
        if (user != null) {
            userRepository.delete(user);
        }

        doctorRepository.delete(doctor);
    }
}
