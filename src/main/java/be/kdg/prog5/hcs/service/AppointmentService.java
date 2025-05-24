package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.security.UserDetailsServiceImpl;
import jakarta.transaction.Transactional;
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
    private final UserDetailsServiceImpl userDetailsService;
    private final PrescriptionService prescriptionService;

    public AppointmentService(final AppointmentRepository appointmentRepository, final UserDetailsServiceImpl userDetailsService, final PrescriptionService prescriptionService) {
        this.appointmentRepository = appointmentRepository;
        this.userDetailsService = userDetailsService;
        this.prescriptionService = prescriptionService;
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
    public Appointment getAppointmentById(final Integer appointmentId) throws NotFoundException, AccessDeniedException, IllegalArgumentException {
        LOGGER.info("Getting appointment with id: {}", appointmentId);

        // fetch user details from the security context
        final CustomUser userDetails = userDetailsService.getLoggedInUser();
        final Appointment appointment;

        // check if the user is an admin or a doctor in that case he can see all appointments
        if(userDetails.isAdmin() || userDetails.isDoctor()){
            appointment = appointmentRepository
                    .findById(appointmentId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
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
    public List<Appointment> searchAppointments(final String searchTerm) throws IllegalArgumentException {
        LOGGER.info("searching all appointments");

        // fetch user details from the security context
        final CustomUser userDetails = userDetailsService.getLoggedInUser();
        final List<Appointment> appointments;

        // If the search term is empty, we return all appointments
        final String searchParameter = searchTerm.isEmpty() ? "%" : searchTerm;

        LOGGER.info("Searching appointments with term: {}, patient_id(): {}, doctor_id(): {}",
                searchParameter, userDetails.getPatient_id(), userDetails.getDoctor_id());

        // Perform the search with the user details so that the user can only see their own appointments
        // for the doctors and patients works the same
        // admins can see all appointments
        if(userDetails.isAdmin()){
            appointments = appointmentRepository.searchAllAppointments(searchParameter);
        }
        else if (userDetails.isDoctor()){
            appointments = appointmentRepository.searchAllAppointmentsForDoctor(searchParameter, userDetails.getDoctor_id());
        }
        else if (userDetails.isPatient()){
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


    public void deleteAppointment(final Appointment appointment) {
        LOGGER.info("Deleting appointment: {}", appointment);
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
            prescriptionService.save(p);
        }

        return savedAppointment;
    }

    private <T> void updateIfChanged(final Supplier<T> getter, final Consumer<T> setter, final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    @Transactional
    public void updateAppointment(final Integer id, final Appointment updatedAppointment) throws ConflictException {
        LOGGER.info("Updating appointment with id: {}", id);

        final Appointment oldAppointment = this.getAppointmentById(id);

        // check if another appointment with the same data exists already
        this.exist(updatedAppointment).ifPresent(a -> {
            if (!a.getId().equals(id)) {
                throw ConflictException.forAppointment();
            }
        });

        // Handle prescriptions separately and properly
        if (updatedAppointment.getPrescriptions() != null) {
            // Clear existing prescriptions first
            if (oldAppointment.getPrescriptions() != null) {
                oldAppointment.getPrescriptions().forEach(p -> p.setAppointment(null));
                oldAppointment.getPrescriptions().clear();
            }

            // Add new prescriptions
            oldAppointment.setPrescriptions(new ArrayList<>(updatedAppointment.getPrescriptions()));
            oldAppointment.getPrescriptions().forEach(p -> p.setAppointment(oldAppointment));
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
