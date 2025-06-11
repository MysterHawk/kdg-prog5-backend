package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.utils.UpdateUtils;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

/**
 * Service class that handles the business logic for appointments.
 */
@Service
@Validated
public class AppointmentService {
    private final Logger logger = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointmentRepository;

    /**
     * @param appointmentRepository the appointment repository
     */
    public AppointmentService(final AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Function to check if an appointment already exists in the database.
     *
     * @param appointment the appointment to check
     * @return the appointment if it exists
     */
    private Optional<Appointment> exist(@NotNull final Appointment appointment) {
        this.logger.info("Checking if appointment exists: {}", appointment);
        return this.appointmentRepository.findByDoctorAndPatientAndDateAppointmentAndLocation(
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDateAppointment(),
                appointment.getLocation()
        );
    }

    /**
     *  Function to get all appointments for a given patient.
     *
     * @param patient the patient
     * @return a list of appointments for the given patient
     */
    public List<Appointment> getAllAppointmentForPatient(@NotNull final Patient patient) {
        this.logger.info("Getting all appointments for patient: {}", patient.getId());
        final List<Appointment> allByPatient = this.appointmentRepository.findAllByPatient(patient);
        this.logger.info("Found {} appointments", allByPatient.size());
        this.logger.debug("Appointments: {}", allByPatient);
        return allByPatient;
    }

    /**
     *  Function to get all patients for a given doctor.
     *
     * @param doctor the doctor
     * @return a list of patients for the given doctor
     */
    public List<Patient> getAllPatientsForDoctor(@NotNull final Doctor doctor) {
        this.logger.info("Getting all patients for doctor: {}", doctor.getId());
        final List<Patient> allByDoctor = this.appointmentRepository.findAllByDoctor(doctor);
        this.logger.info("Found {} patients", allByDoctor.size());
        this.logger.debug("Patients: {}", allByDoctor);
        return allByDoctor;
    }

    /**
     * Function to get an appointment by id.
     *
     * @param appointmentId - the appointment id
     * @param role - the user role
     * @param doctorId - the doctor id
     * @param patientId - the patient id
     * @return the appointment with the given id
     */
    @Transactional
    public Appointment getAppointmentById(@NotNull final Integer appointmentId,
                                          @NotNull final UserRole role,
                                          final Integer doctorId,
                                          final Integer patientId
    ) {
        this.logger.info("Getting appointment with id: {}", appointmentId);

        final Appointment appointment = this.findAppointmentByUserRole(appointmentId, role, doctorId, patientId);

        // Force the loading of the prescriptions collection while the session is still open
        if(appointment.getPrescriptions() != null) { // Avoid NPE
            this.logger.info("Appointment prescriptions size {}", appointment.getPrescriptions().size());
        }

        this.logger.debug("Appointment: {}", appointment);
        return appointment;
    }

    /**
     * Function to find an appointment by user role.
     *
     * @param appointmentId - the appointment id
     * @param role - the user role
     * @param doctorId - the doctor id
     * @param patientId - the patient id
     * @return the appointment with the given id
     * @throws IllegalArgumentException - if the user role is not valid
     * @throws NotFoundException - if the appointment is not found
     */
    private Appointment findAppointmentByUserRole(@NotNull final Integer appointmentId,
                                                  @NotNull final UserRole role,
                                                  final Integer doctorId,
                                                  final Integer patientId
    ) throws IllegalArgumentException, NotFoundException {

        if (role.isAdmin()) {
            this.logger.info("User is an admin, he can see all appointments");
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

    /**
     * Finds all appointments by the given search term and user role
     *
     * @param searchTerm the search term
     * @param role - the role of the user
     * @param doctorId - the doctor id
     * @param patientId - the patient id
     * @return the list of appointments
     */
    @Transactional
    public List<Appointment> searchAppointments(@NotNull final String searchTerm,
                                                @NotNull final UserRole role,
                                                final Integer doctorId,
                                                final Integer patientId
    ) {
        this.logger.info("searching all appointments");

        // If the search term is empty, we use a wildcard to remove the filters
        final String searchParameter = searchTerm.isEmpty() ? "%" : searchTerm;

        final List<Appointment> appointments = this.searchAppointmentsByRole(
                searchParameter,
                role,
                doctorId,
                patientId
        );

        this.logger.info("Searching appointments with term: {}", searchParameter);
        this.logger.info("Found n.{} appointments", appointments.size());
        this.logger.debug("Appointments {}", appointments);
        return appointments;
    }

    /**
     * Finds all appointments by the given search term and user role (contains the logic for the search)
     *
     * @param searchParameter the search parameter
     * @param role the role of the user
     * @param doctorId the doctor id
     * @param patientId the patient id
     * @return the list of appointments
     * @throws IllegalArgumentException if the doctor id or patient id is null
     */
    private List<Appointment> searchAppointmentsByRole(@NotNull final String searchParameter,
                                                       @NotNull final UserRole role,
                                                       final Integer doctorId,
                                                       final Integer patientId
    ) throws IllegalArgumentException {

        if (role.isAdmin()) {
            this.logger.info("User is admin - fetching all appointments");
            return this.appointmentRepository.searchAllAppointments(searchParameter);
        } else if (role.isDoctor()) {
            this.logger.info("User is doctor - doctor id: {}", doctorId);
            if (doctorId == null)
                throw new IllegalArgumentException("Doctor id cannot be null");

            return this.appointmentRepository.searchAllAppointmentsForDoctor(searchParameter, doctorId);
        } else if (role.isPatient()) {
            this.logger.info("User is patient - patient id: {}", patientId);
            if (patientId == null)
                throw new IllegalArgumentException("Patient id cannot be null");

            return this.appointmentRepository.searchAllAppointmentsForPatient(searchParameter, patientId);
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in searchAppointments");
        }
    }


    /**
     * Function to delete an appointment from the database
     *
     * @param appointment the appointment to delete
     */
    @Transactional
    public void deleteAppointment(@NotNull final Appointment appointment) {
        this.logger.info("Deleting appointment: {}", appointment);
        this.appointmentRepository.delete(appointment);
    }

    /**
     *  Function to check if another appointment with the same data exists already (for create)
     *
     * @param newAppointment the appointment to check
     * @throws ConflictException if another appointment with the same data exists already
     */
    private void checkNewAppointmentDuplicate(@NotNull final Appointment newAppointment) throws ConflictException {
        this.exist(newAppointment).ifPresent(a -> {
            throw ConflictException.forAppointment();
        });
    }

    /**
     * Function to create a new appointment
     *
     * @param newAppointment the appointment to create
     * @return the created appointment
     */
    public Appointment createAppointment(@NotNull final Appointment newAppointment) {
        this.logger.info("Creating appointment: {}", newAppointment);
        // check if another appointment with the same data exists already
        this.checkNewAppointmentDuplicate(newAppointment);
        // save the appointment
        return this.appointmentRepository.save(newAppointment);
    }

    /**
     * Function to check if another appointment with the same data exists already (for update)
     *
     * @param updatedAppointment the appointment with the new data
     * @param appointmentId the id of the appointment to update
     * @throws ConflictException if another appointment with the same data exists already
     */
    private void checkUpdateAppointmentDuplicate(@NotNull final Appointment updatedAppointment, @NotNull final Integer appointmentId) throws ConflictException {
        this.exist(updatedAppointment).ifPresent(a -> {
            if (!a.getId().equals(appointmentId)) {
                throw ConflictException.forAppointment();
            }
        });
    }

    /**
     * Function to check if the appointment is full (has all fields filled)
     *
     * @param updatedAppointment the appointment with the new data
     * @return true if the appointment is full, false otherwise
     */
    private boolean checkIfUpdatedAppointmentIsFull(@NotNull final Appointment updatedAppointment){
        return updatedAppointment.getDateAppointment() != null &&
                updatedAppointment.getDoctor() != null &&
                updatedAppointment.getPatient() != null &&
                updatedAppointment.getLocation() != null;
    }

    /**
     * Function to update an appointment
     *
     * @param oldAppointment the appointment to update
     * @param updatedAppointment the appointment with the new data
     */
    @Transactional
    public void updateAppointment(@NotNull final Appointment oldAppointment, @NotNull final Appointment updatedAppointment) {
        this.logger.info("Updating appointment with id: {}", oldAppointment.getId());

        // check if another appointment with the same data exists already
        // this problem only occurs if the appointment is full (has all fields filled)
        if(this.checkIfUpdatedAppointmentIsFull(updatedAppointment))
            this.checkUpdateAppointmentDuplicate(updatedAppointment, oldAppointment.getId());

        // compare the new appointment with the old appointment and update the fields that are different
        UpdateUtils.updateIfChanged(oldAppointment::getDoctor, oldAppointment::setDoctor, updatedAppointment.getDoctor());
        UpdateUtils.updateIfChanged(oldAppointment::getPatient, oldAppointment::setPatient, updatedAppointment.getPatient());
        UpdateUtils.updateIfChanged(oldAppointment::getDateAppointment, oldAppointment::setDateAppointment, updatedAppointment.getDateAppointment());
        UpdateUtils.updateIfChanged(oldAppointment::getLocation, oldAppointment::setLocation, updatedAppointment.getLocation());

        this.appointmentRepository.save(oldAppointment);
    }
}
