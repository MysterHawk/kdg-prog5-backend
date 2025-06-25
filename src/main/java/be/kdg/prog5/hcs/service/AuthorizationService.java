package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * This service is used to check if a user is authorized to perform a certain action.
 */
@Service
@Validated
@AllArgsConstructor
@SuppressWarnings({"PMD.CommentSize", "PMD.TooManyMethods"})
public class AuthorizationService {
    /**
     * Patient repository for fetching patient data.
     */
    private final PatientRepository patRepo;
    /**
     * Prescription repository for fetching prescription data.
     */
    private final PrescriptionRepository presRepo;
    /**
     * Appointment repository for fetching appointment data.
     */
    private final AppointmentRepository appRepo;
    /**
     * Doctor repository for fetching doctor data.
     */
    private final DoctorRepository docRepo;

    /**
     * Fetch doctor's by id.
     *
     * @param doctorId - the id of the doctor
     * @return Doctor - the doctor with the given id
     * @throws NotFoundException - if the doctor with the given id does not exist
     */
    // -- Generic entity retrieval with exception handling
    private Doctor getDoctorById(final int doctorId) {
        return this.docRepo.findById(doctorId)
                .orElseThrow(() -> NotFoundException.forDoctor(doctorId));
    }

    /**
     * Fetch patient by id.
     *
     * @param patientId - the id of the patient
     * @return Patient - the patient with the given id
     * @throws NotFoundException - if the patient with the given id does not exist
     */
    private Patient getPatientById(final int patientId) {
        return this.patRepo.findById(patientId)
                .orElseThrow(() -> NotFoundException.forPatient(patientId));
    }

    /**
     * Fetch appointment by id.
     *
     * @param appointmentId - the id of the appointment
     * @return Appointment - the appointment with the given id
     * @throws NotFoundException - if the appointment with the given id does not exist
     */
    private Appointment getAppointmentById(final int appointmentId) {
        return this.appRepo.findById(appointmentId)
                .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
    }

    /**
     * Fetch prescription by id.
     *
     * @param prescriptionId - the id of the prescription
     * @return Prescription - the prescription with the given id
     * @throws NotFoundException - if the prescription with the given id does not exist
     */
    private Prescription getPrescriptionById(final int prescriptionId) {
        return this.presRepo.findById(prescriptionId)
                .orElseThrow(() -> NotFoundException.forPrescription(prescriptionId));
    }

    /**
     * Checks if the user is valid (not null).
     *
     * @param user - the user to check
     * @return boolean - true if not null, false otherwise
     */
    // -- Null safety helpers
    private boolean isValidUser(final CustomUser user) {
        return this.isValidEntity(user);
    }

    /**
     * Checks if the entity is valid (not null).
     *
     * @param entity - the entity to check
     * @return boolean - true if not null, false otherwise
     */
    private boolean isValidEntity(final Object entity) {
        return entity != null;
    }

    // -- Ownership check helpers

    /**
     * Checks if the user is a doctor and owner of the doctor.
     *
     * @param user   - the user to check
     * @param doctor - the doctor to check
     * @return boolean - true if the user is a doctor and owner of the doctor, false otherwise
     */
    private boolean isDoctorOwner(@NotNull final CustomUser user, @NotNull final Doctor doctor) {
        return user.isDoctor() && doctor.getId().equals(user.getDoctorId());
    }

    /**
     * Checks if the user is a patient and owner of the patient.
     *
     * @param user    - the user to check
     * @param patient - the patient to check
     * @return boolean - true if the user is a patient and owner of the patient, false otherwise
     */
    private boolean isPatientOwner(@NotNull final CustomUser user, @NotNull final Patient patient) {
        return user.isPatient() && patient.getId().equals(user.getPatientId());
    }

    /**
     * Checks if the user is a doctor and owner of the appointment.
     *
     * @param user        - the user to check
     * @param appointment - the appointment to check
     * @return boolean - true if the user is a doctor and owner of the appointment, false otherwise
     */
    private boolean isAppointmentDoctorOwner(@NotNull final CustomUser user, @NotNull final Appointment appointment) {
        return user.isDoctor() && appointment.getDoctor().getId().equals(user.getDoctorId());
    }

    /**
     * Checks if the user is a patient and owner of the appointment.
     *
     * @param user        - the user to check
     * @param appointment - the appointment to check
     * @return boolean - true if the user is a patient and owner of the appointment, false otherwise
     */
    private boolean isAppointmentPatientOwner(@NotNull final CustomUser user, @NotNull final Appointment appointment) {
        return user.isPatient() && appointment.getPatient().getId().equals(user.getPatientId());
    }

    /**
     * Checks if the user is a doctor and owner of the prescription.
     *
     * @param user         - the user to check
     * @param prescription - the prescription to check
     * @return boolean - true if the user is a doctor and owner of the prescription, false otherwise
     */
    private boolean isPrescriptionDoctorOwner(@NotNull final CustomUser user, @NotNull final Prescription prescription) {
        return user.isDoctor() && prescription.getDoctorId().equals(user.getDoctorId());
    }

    /**
     * Checks if the user is a patient and owner of the prescription.
     *
     * @param user         - the user to check
     * @param prescription - the prescription to check
     * @return boolean - true if the user is a patient and owner of the prescription, false otherwise
     */
    private boolean isPrescriptionPatientOwner(@NotNull final CustomUser user, @NotNull final Prescription prescription) {
        return user.isPatient() && prescription.getPatientId().equals(user.getPatientId());
    }

    // -- Core authorization logic

    /**
     * Checks if the user can update or delete the appointment.
     *
     * @param user        - the user to check
     * @param appointment - the appointment to check
     * @return boolean - true if the user can update or delete the appointment, false otherwise
     */
    private boolean canUpdateOrDeleteAppointment(@NotNull final CustomUser user, final Appointment appointment) {
        return user.isAdmin() || user.isDoctor() && this.isAppointmentDoctorOwner(user, appointment);
    }

    /**
     * Checks if the user can update or delete the prescription.
     *
     * @param user         - the user to check
     * @param prescription - the prescription to check
     * @return boolean - true if the user can update or delete the prescription, false otherwise
     */
    private boolean canUpdateOrDeletePrescription(@NotNull final CustomUser user, final Prescription prescription) {
        return user.isAdmin() || user.isDoctor() && this.isPrescriptionDoctorOwner(user, prescription);
    }

    /**
     * Checks if the user can update the doctor.
     *
     * @param user   - the user to check
     * @param doctor - the doctor to check
     * @return boolean - true if the user can update the doctor, false otherwise
     */
    private boolean canUpdateDoctor(@NotNull final CustomUser user, final Doctor doctor) {
        return user.isAdmin() || user.isDoctor() && this.isDoctorOwner(user, doctor);
    }

    /**
     * Checks if the user can update the patient.
     *
     * @param user    - the user to check
     * @param patient - the patient to check
     * @return boolean - true if the user can update the patient, false otherwise
     */
    private boolean canUpdatePatient(@NotNull final CustomUser user, final Patient patient) {
        return user.isAdmin() || user.isDoctor() || user.isPatient() && this.isPatientOwner(user, patient);
    }


    // -- Delete authorization (admin only)

    /**
     * Checks if the user can delete the doctor.
     *
     * @param user   - the user to check
     * @param doctor - the doctor to check
     * @return true if the user is an admin and the doctor is valid
     */
    public boolean canDeleteDoctor(@NotNull final CustomUser user, final Doctor doctor) {
        return this.isValidEntity(doctor) && user.isAdmin();
    }

    /**
     * Checks if the user can delete the patient.
     *
     * @param user    - the user to check
     * @param patient - the patient to check
     * @return true if the user is an admin and the patient is valid
     */
    public boolean canDeletePatient(@NotNull final CustomUser user, final Patient patient) {
        return this.isValidEntity(patient) && user.isAdmin();
    }

    // -- Create authorization

    /**
     * Checks if the user can update their own profile as a doctor.
     *
     * @param user - the user to check
     * @return true if the user is a doctor
     */
    public boolean canUpdateProfileDoctor(final CustomUser user) {
        return this.isValidUser(user) && user.isDoctor();
    }

    /**
     * Checks if the user can update their own profile as a patient.
     *
     * @param user - the user to check
     * @return true if the user is a patient
     */
    public boolean canUpdateProfilePatient(final CustomUser user) {
        return this.isValidUser(user) && user.isPatient();
    }

    /**
     * Checks if the user can access the edit page for a doctor.
     *
     * @param user     - the user to check
     * @param doctorId - the doctor to check
     * @return true if the user is an admin
     */
    public boolean canAccessEditPageDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        return this.isValidUser(user) && user.isAdmin() && this.getDoctorById(doctorId) != null;
    }

    /**
     * Checks if the user can access the edit page for a patient.
     *
     * @param user      - the user to check
     * @param patientId - the patient to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canAccessEditPagePatient(final CustomUser user, @NotNull final Integer patientId) {
        return this.isValidUser(user) && (user.isAdmin() || user.isDoctor()) && this.getPatientById(patientId) != null;
    }

    /**
     * Checks if the user can create a new doctor.
     *
     * @param user - the user to check
     * @return true if the user is an admin
     */
    public boolean canCreateDoctor(final CustomUser user) {
        return this.isValidUser(user) && user.isAdmin();
    }

    /**
     * Checks if the user can create a new patient.
     *
     * @param user - the user to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canCreatePatient(final CustomUser user) {
        return this.isValidUser(user) && (user.isAdmin() || user.isDoctor());
    }

    /**
     * Checks if the user can create a new appointment.
     *
     * @param user - the user to check
     * @return true if the user is an admin or a doctor or a patient
     */
    public boolean canCreateAppointment(final CustomUser user) {
        return this.isValidUser(user) && (user.isAdmin() || user.isDoctor() || user.isPatient());
    }

    /**
     * Checks if the user can create a new prescription.
     *
     * @param user - the user to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canCreatePrescription(final CustomUser user) {
        return this.isValidUser(user) && (user.isAdmin() || user.isDoctor());
    }

    // -- Read authorization

    /**
     * Checks if the user can read a doctor by id.
     *
     * @param user     - the user to check
     * @param doctorId - the doctor id to check
     * @return true if the user is an admin or a patient or the doctor owner
     */
    public boolean canReadDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        return this.isValidUser(user)
                && (
                user.isAdmin()
                        || user.isPatient()
                        || user.isDoctor() && this.isDoctorOwner(user, this.getDoctorById(doctorId))
        );
    }

    /**
     * Checks if the user can read a patient by id.
     *
     * @param user      - the user to check
     * @param patientId - the patient id to check
     * @return true if the user is an admin or a doctor or the patient owner
     */
    public boolean canReadPatient(final CustomUser user, @NotNull final Integer patientId) {
        return this.isValidUser(user)
                && (
                user.isAdmin()
                        || user.isDoctor()
                        || user.isPatient() && this.isPatientOwner(user, this.getPatientById(patientId)
                )
        );
    }

    /**
     * Checks if the user can read an appointment by id.
     *
     * @param user          - the user to check
     * @param appointmentId - the appointment id to check
     * @return true if the user is an admin or a doctor owner or the patient owner
     */
    public boolean canReadAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        final Appointment appointment = this.getAppointmentById(appointmentId);

        return this.isValidUser(user)
                && (
                user.isAdmin()
                        || user.isDoctor() && this.isAppointmentDoctorOwner(user, appointment)
                        || user.isPatient() && this.isAppointmentPatientOwner(user, appointment)
        );
    }

    /**
     * Checks if the user can read a prescription by id.
     *
     * @param user           - the user to check
     * @param prescriptionId - the prescription to check
     * @return true if the user is an admin or a doctor owner or the patient owner
     */
    public boolean canReadPrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        final Prescription prescription = this.getPrescriptionById(prescriptionId);

        return this.isValidUser(user)
                && (
                user.isAdmin()
                        || user.isDoctor() && this.isPrescriptionDoctorOwner(user, prescription)
                        || user.isPatient() && this.isPrescriptionPatientOwner(user, prescription)
        );
    }

    /**
     * Checks if the user can read all patients api.
     *
     * @param user - the user to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canReadAllPatients(final CustomUser user) {
        return this.isValidUser(user) && (user.isAdmin() || user.isDoctor() || user.isPatient());
    }

    /**
     * Checks if the user can read all patient's page.
     *
     * @param user - the user to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canReadAllPatientsPage(final CustomUser user) {
        return this.isValidUser(user) && (user.isAdmin() || user.isDoctor());
    }

    /**
     * Checks if the user can read all doctors api.
     *
     * @param user - the user to check
     * @return true if the user is an admin or a doctor or a patient
     */
    public boolean canReadAllDoctors(final CustomUser user) {
        return this.isValidUser(user) && (user.isAdmin() || user.isDoctor() || user.isPatient());
    }

    /**
     * Checks if the user can read all appointments api.
     *
     * @param user - the user to check
     * @return true if the user is an admin or a doctor or a patient
     */
    public boolean canReadAllAppointments(final CustomUser user) {
        return this.isValidUser(user) && (user.isAdmin() || user.isDoctor() || user.isPatient());
    }

    // -- Update authorization by ID

    /**
     * Checks if the user can update the doctor.
     *
     * @param user     - the user to check
     * @param doctorId - the doctor to check
     * @return true if the user can update the doctor, false otherwise
     */
    public boolean canUpdateDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        return this.isValidUser(user) && this.canUpdateDoctor(user, this.getDoctorById(doctorId));
    }

    /**
     * Checks if the user can update the patient.
     *
     * @param user      - the user to check
     * @param patientId - the patient to check
     * @return true if the user can update the patient, false otherwise
     */
    public boolean canUpdatePatient(final CustomUser user, @NotNull final Integer patientId) {
        return this.isValidUser(user) && this.canUpdatePatient(user, this.getPatientById(patientId));
    }

    /**
     * Checks if the user can update the appointment.
     *
     * @param user          - the user to check
     * @param appointmentId - the appointment to check
     * @return true if the user can update the appointment, false otherwise
     */
    public boolean canUpdateAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        return this.isValidUser(user) && this.canUpdateOrDeleteAppointment(user, this.getAppointmentById(appointmentId));
    }

    /**
     * Checks if the user can update the prescription.
     *
     * @param user           - the user to check
     * @param prescriptionId - the prescription to check
     * @return true if the user can update the prescription, false otherwise
     */
    public boolean canUpdatePrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        return this.isValidUser(user) && this.canUpdateOrDeletePrescription(user, this.getPrescriptionById(prescriptionId));
    }

    // -- Delete authorization by ID

    /**
     * Checks if the user can delete the doctor.
     *
     * @param user     - the user to check
     * @param doctorId - the doctor to check
     * @return true if the user can delete the doctor, false otherwise
     */
    public boolean canDeleteDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        return this.isValidUser(user) && this.canDeleteDoctor(user, this.getDoctorById(doctorId));
    }

    /**
     * Checks if the user can delete the patient.
     *
     * @param user      - the user to check
     * @param patientId - the patient to check
     * @return true if the user can delete the patient, false otherwise
     */
    public boolean canDeletePatient(final CustomUser user, @NotNull final Integer patientId) {
        return this.isValidUser(user) && this.canDeletePatient(user, this.getPatientById(patientId));
    }

    /**
     * Checks if the user can delete the appointment.
     *
     * @param user          - the user to check
     * @param appointmentId - the appointment to check
     * @return true if the user can delete the appointment, false otherwise
     */
    public boolean canDeleteAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        return this.isValidUser(user) && this.canUpdateOrDeleteAppointment(user, this.getAppointmentById(appointmentId));
    }

    /**
     * Checks if the user can delete the prescription.
     *
     * @param user           - the user to check
     * @param prescriptionId - the prescription to check
     * @return true if the user can delete the prescription, false otherwise
     */
    public boolean canDeletePrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        return this.isValidUser(user) && this.canUpdateOrDeletePrescription(user, this.getPrescriptionById(prescriptionId));
    }
}
