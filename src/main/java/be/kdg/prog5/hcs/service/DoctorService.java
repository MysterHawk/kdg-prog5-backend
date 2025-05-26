package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.security.SecurityUtils;
import be.kdg.prog5.hcs.security.UserDetailsServiceImpl;
import be.kdg.prog5.hcs.security.UserService;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class DoctorService {
    private final Logger LOGGER = LoggerFactory.getLogger(DoctorService.class);
    private final DoctorRepository doctorRepository;
    private final UserService userService;

    public DoctorService(final DoctorRepository doctorRepository, final UserService userService) {
        this.doctorRepository = doctorRepository;
        this.userService = userService;
    }

    private Optional<Doctor> getDoctorByEmail(final String email) {
        return doctorRepository.findByEmail(email);
    }

    public List<Doctor> getAllDoctors() {
        LOGGER.info("Getting all doctors");

        Optional<CustomUser> currentUser = SecurityUtils.getCurrentUser();
        List<Doctor> doctors;

        if (currentUser.isPresent() && currentUser.get().isDoctor()) {
            // If current user is a doctor, return only their own record
            Doctor doctor = getDoctorById(currentUser.get().getDoctor_id());
            doctors = Collections.singletonList(doctor);
        } else {
            // Otherwise, return all doctors
            doctors = doctorRepository.findAll();
        }

        LOGGER.info("Found {} doctors", doctors.size());
        LOGGER.debug("Found doctors: {}", doctors);

        return doctors;
    }

    @Named("doctorIdToDoctor")
    public Doctor getDoctorById(final Integer id) throws NotFoundException {
        LOGGER.info("Getting doctor with id {}", id);

        if (id == null){
            LOGGER.debug("doctorId is null, returning..");
            return null; // This is needed for mapstruct to work
        }

        final Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> NotFoundException.forDoctor(id));
        LOGGER.debug("Found doctor {}", doctor);
        return doctor;
    }

    public Doctor createDoctor(final Doctor doctor) throws ConflictException {
        LOGGER.info("Creating doctor {}", doctor);

        // Check if the email is already in use in case throw an error
        this.getDoctorByEmail(doctor.getEmail()).ifPresent(d -> {
            throw ConflictException.forDoctorEmail(doctor.getEmail());
        });

        return doctorRepository.save(doctor);
    }

    private <T> void updateIfChanged(final Supplier<T> getter, final Consumer<T> setter, final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }
    public void updateDoctor(final int id, final Doctor data) throws ConflictException, AccessDeniedException {
        LOGGER.info("Updating doctor with id {}", id);
        final Doctor doctor = getDoctorById(id);

        // fetch user details from the security context
        final CustomUser userDetails = SecurityUtils.getCurrentUser().orElseThrow(
                () -> new AccessDeniedException("You are not logged in, you can't access this resource. Please login first.")
        );

        // Check if the user is the owner of the doctor
        if(userDetails.isDoctor() && !userDetails.getDoctor_id().equals(id)){
            throw new AccessDeniedException("You can't access this resource.");
        }

        if(userDetails.isDoctor() || userDetails.isAdmin()) {
            // Check if the email is already in use in case throw an error
            this.getDoctorByEmail(data.getEmail()).ifPresent(d -> {
                if (d.getId() != id) {
                    throw ConflictException.forDoctorEmail(data.getEmail());
                }
            });

            // Update fields if they are different from the current ones
            updateIfChanged(doctor::getName, doctor::setName, data.getName());
            updateIfChanged(doctor::getSurname, doctor::setSurname, data.getSurname());
            updateIfChanged(doctor::getEmail, doctor::setEmail, data.getEmail());
            updateIfChanged(doctor::getBirthDate, doctor::setBirthDate, data.getBirthDate());
            updateIfChanged(doctor::getGender, doctor::setGender, data.getGender());

            doctorRepository.save(doctor);
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in updateDoctor method");
        }
    }

    // admin only other users can't touch this
    public void deleteDoctor(final Doctor doctor){
        LOGGER.info("Deleting doctor {}", doctor);

        // Delete the associated user if it exists
        userService.deleteDoctor(doctor);

        doctorRepository.delete(doctor);
    }
}
