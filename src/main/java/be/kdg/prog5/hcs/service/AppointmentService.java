package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import be.kdg.prog5.hcs.utils.UpdateUtils;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
public class AppointmentService {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;

    public AppointmentService(final AppointmentRepository appointmentRepository, final PrescriptionRepository prescriptionRepository) {
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    private Optional<Appointment> exist(@NotNull final Appointment appointment) {
        this.LOGGER.info("Checking if appointment exists: {}", appointment);
        return this.appointmentRepository.findByDoctorAndPatientAndDateAppointmentAndLocation(
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDateAppointment(),
                appointment.getLocation()
        );
    }

    public List<Appointment> getAllAppointmentForPatient(@NotNull final Patient patient) {
        this.LOGGER.info("Getting all appointments for patient: {}", patient.getId());
        final List<Appointment> allByPatient = this.appointmentRepository.findAllByPatient(patient);
        this.LOGGER.info("Found {} appointments", allByPatient.size());
        this.LOGGER.debug("Appointments: {}", allByPatient);
        return allByPatient;
    }

    public List<Patient> getAllPatientsForDoctor(@NotNull final Doctor doctor) {
        this.LOGGER.info("Getting all patients for doctor: {}", doctor.getId());
        final List<Patient> allByDoctor = this.appointmentRepository.findAllByDoctor(doctor);
        this.LOGGER.info("Found {} patients", allByDoctor.size());
        this.LOGGER.debug("Patients: {}", allByDoctor);
        return allByDoctor;
    }

    @Transactional
    public Appointment getAppointmentById(@NotNull final Integer appointmentId,
                                          @NotNull final UserRole role,
                                          final Integer doctorId,
                                          final Integer patientId
    ) {
        this.LOGGER.info("Getting appointment with id: {}", appointmentId);

        final Appointment appointment = this.findAppointmentByUserRole(appointmentId, role, doctorId, patientId);

        // Force the loading of the prescriptions collection while the session is still open
        if(appointment.getPrescriptions() != null) { // Avoid NPE
            this.LOGGER.info("Appointment prescriptions size {}", appointment.getPrescriptions().size());
        }

        this.LOGGER.debug("Appointment: {}", appointment);
        return appointment;
    }

    private Appointment findAppointmentByUserRole(@NotNull final Integer appointmentId,
                                                  @NotNull final UserRole role,
                                                  final Integer doctorId,
                                                  final Integer patientId
    ) throws IllegalArgumentException, NotFoundException {

        if (role.isAdmin()) {
            this.LOGGER.info("User is an admin, he can see all appointments");
            return this.appointmentRepository
                    .findById(appointmentId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
        } else if (role.isDoctor()) {
            if (doctorId == null)
                throw new IllegalArgumentException("Doctor id cannot be null");

            return this.appointmentRepository
                    .findByIdAndDoctorId(appointmentId, doctorId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
        } else if (role.isPatient()) {
            if (patientId == null)
                throw new IllegalArgumentException("Patient id cannot be null");

            return this.appointmentRepository
                    .findByIdAndPatientId(appointmentId, patientId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getAppointmentById");
        }
    }

    @Transactional
    public List<Appointment> searchAppointments(@NotNull final String searchTerm,
                                                @NotNull final UserRole role,
                                                final Integer doctorId,
                                                final Integer patientId
    ) {
        this.LOGGER.info("searching all appointments");

        // If the search term is empty, we use a wildcard to remove the filters
        final String searchParameter = searchTerm.isEmpty() ? "%" : searchTerm;

        final List<Appointment> appointments = this.searchAppointmentsByRole(
                searchParameter,
                role,
                doctorId,
                patientId
        );

        this.LOGGER.info("Searching appointments with term: {}", searchParameter);
        this.LOGGER.info("Found n.{} appointments", appointments.size());
        this.LOGGER.debug("Appointments {}", appointments);
        return appointments;
    }

    private List<Appointment> searchAppointmentsByRole(@NotNull final String searchParameter,
                                                       @NotNull final UserRole role,
                                                       final Integer doctorId,
                                                       final Integer patientId
    ) throws IllegalArgumentException {

        if (role.isAdmin()) {
            this.LOGGER.info("User is admin - fetching all appointments");
            return this.appointmentRepository.searchAllAppointments(searchParameter);
        } else if (role.isDoctor()) {
            this.LOGGER.info("User is doctor - doctor id: {}", doctorId);
            if (doctorId == null)
                throw new IllegalArgumentException("Doctor id cannot be null");

            return this.appointmentRepository.searchAllAppointmentsForDoctor(searchParameter, doctorId);
        } else if (role.isPatient()) {
            this.LOGGER.info("User is patient - patient id: {}", patientId);
            if (patientId == null)
                throw new IllegalArgumentException("Patient id cannot be null");

            return this.appointmentRepository.searchAllAppointmentsForPatient(searchParameter, patientId);
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in searchAppointments");
        }
    }


    @Transactional
    public void deleteAppointment(@NotNull final Appointment appointment) {
        this.LOGGER.info("Deleting appointment: {}", appointment);
        this.appointmentRepository.delete(appointment);
    }

    private void checkNewAppointmentDuplicate(@NotNull final Appointment newAppointment) throws ConflictException {
        this.exist(newAppointment).ifPresent(a -> {
            throw ConflictException.forAppointment();
        });
    }

    public Appointment createAppointment(@NotNull final Appointment newAppointment) {
        this.LOGGER.info("Creating appointment: {}", newAppointment);
        // check if another appointment with the same data exists already
        this.checkNewAppointmentDuplicate(newAppointment);

        // save the appointment
        final Appointment savedAppointment = this.appointmentRepository.save(newAppointment);

        // link all prescriptions to the appointment
        for (final Prescription p : newAppointment.getPrescriptions()) {
            p.setAppointment(savedAppointment);
            this.prescriptionRepository.save(p);
        }

        return savedAppointment;
    }

    private void checkUpdateAppointmentDuplicate(@NotNull final Appointment updatedAppointment, @NotNull final Integer appointmentId) throws ConflictException {
        this.exist(updatedAppointment).ifPresent(a -> {
            if (!a.getId().equals(appointmentId)) {
                throw ConflictException.forAppointment();
            }
        });
    }

    private boolean checkIfUpdatedAppointmentIsFull(@NotNull final Appointment updatedAppointment){
        return updatedAppointment.getDateAppointment() != null &&
                updatedAppointment.getDoctor() != null &&
                updatedAppointment.getPatient() != null &&
                updatedAppointment.getLocation() != null;
    }

    @Transactional
    public void updateAppointment(@NotNull final Appointment oldAppointment, @NotNull final Appointment updatedAppointment) {
        this.LOGGER.info("Updating appointment with id: {}", oldAppointment.getId());

        // check if another appointment with the same data exists already
        // this problem only occurs if the appointment is full (has all fields filled)
        if(this.checkIfUpdatedAppointmentIsFull(updatedAppointment))
            this.checkUpdateAppointmentDuplicate(updatedAppointment, oldAppointment.getId());

        // Handle prescriptions separately and properly
        if (updatedAppointment.getPrescriptions() != null) {
            final List<Prescription> newPrescriptions = updatedAppointment.getPrescriptions();

            if(oldAppointment.getPrescriptions() != null) {
                // remove prescriptions no longer in the updated list
                oldAppointment.getPrescriptions().removeIf(p -> !newPrescriptions.contains(p));
            }

            // add prescriptions that are new
            for (final Prescription p : newPrescriptions) {
                if (oldAppointment.getPrescriptions() != null && !oldAppointment.getPrescriptions().contains(p)) {
                    p.setAppointment(oldAppointment);
                    oldAppointment.getPrescriptions().add(p);
                }
            }
        }

        // compare the new appointment with the old appointment and update the fields that are different
        UpdateUtils.updateIfChanged(oldAppointment::getDoctor, oldAppointment::setDoctor, updatedAppointment.getDoctor());
        UpdateUtils.updateIfChanged(oldAppointment::getPatient, oldAppointment::setPatient, updatedAppointment.getPatient());
        UpdateUtils.updateIfChanged(oldAppointment::getDateAppointment, oldAppointment::setDateAppointment, updatedAppointment.getDateAppointment());
        UpdateUtils.updateIfChanged(oldAppointment::getPrescriptions, oldAppointment::setPrescriptions, updatedAppointment.getPrescriptions());
        UpdateUtils.updateIfChanged(oldAppointment::getLocation, oldAppointment::setLocation, updatedAppointment.getLocation());

        this.appointmentRepository.save(oldAppointment);
    }
}
