package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.security.SecurityUtils;
import be.kdg.prog5.hcs.security.UserDetailsServiceImpl;
import jakarta.transaction.Transactional;
import lombok.SneakyThrows;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class AppointmentService {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;

    public AppointmentService(final AppointmentRepository appointmentRepository, final PrescriptionRepository prescriptionRepository) {
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    private Optional<Appointment> exist(final Appointment appointment) {
        return appointmentRepository.findByDoctorAndPatientAndDateAppointmentAndLocation(
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDateAppointment(),
                appointment.getLocation()
        );
    }

    public List<Appointment> getAllAppointmentForPatient(final Patient patient) {
        LOGGER.info("Getting all appointments for patient: {}", patient.getId());
        final List<Appointment> allByPatient = appointmentRepository.findAllByPatient(patient);
        LOGGER.info("Found {} appointments", allByPatient.size());
        LOGGER.debug("Appointments: {}", allByPatient);
        return allByPatient;
    }

    public List<Patient> getAllPatientsForDoctor(final Doctor doctor) {
        LOGGER.info("Getting all patients for doctor: {}", doctor.getId());
        final List<Patient> allByDoctor = appointmentRepository.findAllByDoctor(doctor);
        LOGGER.info("Found {} patients", allByDoctor.size());
        LOGGER.debug("Patients: {}", allByDoctor);
        return allByDoctor;
    }

    @Transactional
    @Named("appointmentIdToAppointment")
    public Appointment getAppointmentById(final Integer appointmentId) throws NotFoundException, AccessDeniedException, IllegalArgumentException, IllegalStateException {
        LOGGER.info("Getting appointment with id: {}", appointmentId);

        if (appointmentId == null) {
            LOGGER.warn("Appointment id is null, returning...");
            return null;
        }

        // fetch user details from the security context
        final CustomUser userDetails = SecurityUtils.getCurrentUser().orElseThrow(
                () -> new AccessDeniedException("You are not logged in, you can't access this resource. Please login first.")
        );

        final Appointment appointment;

        // check if the appointment exists
        // 403 checks happens later on, if the appointment exists
        if(!appointmentRepository.existsById(appointmentId))
            throw NotFoundException.forAppointment(appointmentId);

        if(userDetails.isAdmin()){
            LOGGER.info("User is an admin, he can see all appointments");
            appointment = appointmentRepository
                    .findById(appointmentId)
                    .orElseThrow(() -> new IllegalStateException("Unexpected state: this should never happen"));
        } else if (userDetails.isDoctor()){
            appointment = appointmentRepository
                    .findByIdAndDoctorId(appointmentId, userDetails.getDoctor_id())
                    .orElseThrow(() -> new AccessDeniedException("You are not allowed to access this appointment"));
        }
        else if(userDetails.isPatient()){
            appointment = appointmentRepository
                    .findByIdAndPatientId(appointmentId, userDetails.getPatient_id())
                    .orElseThrow(() -> new AccessDeniedException("You are not allowed to access this appointment"));
        }
        else{
            throw new IllegalArgumentException("Other roles still not implemented in getAppointmentById");
        }


        // Force the loading of the prescriptions collection while the session is still open
        appointment.getPrescriptions().size();  // Triggers loading of prescriptions
        LOGGER.debug("Appointment: {}", appointment);
        return appointment;
    }

    @Transactional
    public List<Appointment> searchAppointments(final String searchTerm) throws IllegalArgumentException, AccessDeniedException {
        LOGGER.info("searching all appointments");

        if(searchTerm == null)
            throw new IllegalArgumentException("Search term cannot be null");

        // fetch user details from the security context
        final CustomUser userDetails = SecurityUtils.getCurrentUser().orElseThrow(
                () -> new AccessDeniedException("You are not logged in, you can't access this resource. Please login first.")
        );
        final List<Appointment> appointments;

        // If the search term is empty, we return all appointments
        final String searchParameter = searchTerm.isEmpty() ? "%" : searchTerm;

        if(userDetails.isAdmin()){
            LOGGER.info("User is admin - fetching all appointments");
            appointments = appointmentRepository.searchAllAppointments(searchParameter);
        }
        else if (userDetails.isDoctor()){
            LOGGER.info("User is doctor - doctor id: {}", userDetails.getDoctor_id());
            appointments = appointmentRepository.searchAllAppointmentsForDoctor(searchParameter, userDetails.getDoctor_id());
        }
        else if (userDetails.isPatient()){
            LOGGER.info("User is patient - patient id: {}", userDetails.getPatient_id());
            appointments = appointmentRepository.searchAllAppointmentsForPatient(searchParameter, userDetails.getPatient_id());
        }
        else {
            throw new IllegalArgumentException("Other roles still not implemented in searchAppointments");
        }


        LOGGER.info("Searching appointments with term: {}", searchParameter);
        LOGGER.info("Found n.{} appointments", appointments.size());
        LOGGER.debug("Appointments {}", appointments);
        return appointments;
    }


    @Transactional
    public void deleteAppointment(final Integer id) throws AccessDeniedException {
        LOGGER.info("Deleting appointment: {}", id);

        // tbh the security checks are redundant here, but it's good to have them
        // the doctor will be already checked if it is authorized to delete the appointment
        // if he is being able to fetch this appointment (checkout getAppointmentById method)
        Appointment appointment = this.getAppointmentById(id);

        // fetch user details from the security context
        final CustomUser userDetails = SecurityUtils.getCurrentUser().orElseThrow(
                () -> new AccessDeniedException("You are not logged in, you can't access this resource. Please login first.")
        );

        // if the user is a doctor, check if he is the doctor of the appointment
        // in that case, he can only delete the appointment if he is the doctor of the appointment
        if(userDetails.isDoctor() && !appointment.getDoctor().getId().equals(userDetails.getDoctor_id())){
            throw new AccessDeniedException("You are not allowed to delete this appointment.");
        }

        appointmentRepository.delete(appointment);
    }

    public Appointment createAppointment(final Appointment newAppointment) throws ConflictException {
        LOGGER.info("Creating appointment: {}", newAppointment);

        // check if another appointment with the same data exists already
        this.exist(newAppointment).ifPresent(a -> {
            throw ConflictException.forAppointment();
        });

        final Appointment savedAppointment = appointmentRepository.save(newAppointment);

        // link all prescriptions to the appointment
        for (Prescription p : newAppointment.getPrescriptions()) {
            p.setAppointment(savedAppointment);
            prescriptionRepository.save(p);
        }

        return savedAppointment;
    }

    private <T> void updateIfChanged(final Supplier<T> getter, final Consumer<T> setter, final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    @Transactional
    public void updateAppointment(final Integer id, final Appointment updatedAppointment) throws ConflictException, AccessDeniedException {
        LOGGER.info("Updating appointment with id: {}", id);

        // tbh, the security checks below are redundant, because the appointment is fetched from the database
        // and the user is checked if he is allowed to access the appointment
        // but I'll keep them here for the sake of completeness
        final Appointment oldAppointment = this.getAppointmentById(id);

        // fetch user details from the security context
        final CustomUser userDetails = SecurityUtils.getCurrentUser().orElseThrow(
                () -> new AccessDeniedException("You are not logged in, you can't access this resource. Please login first.")
        );

        // if the user is a doctor, check if he is the doctor of the appointment
        // in that case, he can only update the appointment if he is the doctor of the appointment
        if(userDetails.isDoctor() && !oldAppointment.getDoctor().getId().equals(userDetails.getDoctor_id())){
            throw new AccessDeniedException("You are not allowed to update this appointment.");
        }

        // check if another appointment with the same data exists already
        this.exist(updatedAppointment).ifPresent(a -> {
            if (!a.getId().equals(id)) {
                throw ConflictException.forAppointment();
            }
        });

        // Handle prescriptions separately and properly
        if (updatedAppointment.getPrescriptions() != null) {
            List<Prescription> newPrescriptions = updatedAppointment.getPrescriptions();

            // remove prescriptions no longer in the updated list
            oldAppointment.getPrescriptions().removeIf(p -> !newPrescriptions.contains(p));

            // add prescriptions that are new
            for (Prescription p : newPrescriptions) {
                if (!oldAppointment.getPrescriptions().contains(p)) {
                    p.setAppointment(oldAppointment);
                    oldAppointment.getPrescriptions().add(p);
                }
            }
        }

        // compare the new appointment with the old appointment and update the fields that are different
        updateIfChanged(oldAppointment::getDoctor, oldAppointment::setDoctor, updatedAppointment.getDoctor());
        updateIfChanged(oldAppointment::getPatient, oldAppointment::setPatient, updatedAppointment.getPatient());
        updateIfChanged(oldAppointment::getDateAppointment, oldAppointment::setDateAppointment, updatedAppointment.getDateAppointment());
        updateIfChanged(oldAppointment::getPrescriptions, oldAppointment::setPrescriptions, updatedAppointment.getPrescriptions());
        updateIfChanged(oldAppointment::getLocation, oldAppointment::setLocation, updatedAppointment.getLocation());

        appointmentRepository.save(oldAppointment);
    }
}
