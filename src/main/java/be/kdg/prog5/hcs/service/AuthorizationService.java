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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class AuthorizationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthorizationService.class);

    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public AuthorizationService(final PatientRepository patientRepository, final PrescriptionRepository prescriptionRepository,
                                final AppointmentRepository appointmentRepository, final DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    // -- Generic entity retrieval with exception handling
    private Doctor getDoctorById(final int doctorId) {
        return this.doctorRepository.findById(doctorId)
                .orElseThrow(() -> NotFoundException.forDoctor(doctorId));
    }

    private Patient getPatientById(final int patientId) {
        return this.patientRepository.findById(patientId)
                .orElseThrow(() -> NotFoundException.forPatient(patientId));
    }

    private Appointment getAppointmentById(final int appointmentId) {
        return this.appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
    }

    private Prescription getPrescriptionById(final int prescriptionId) {
        return this.prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> NotFoundException.forPrescription(prescriptionId));
    }

    // -- Null safety helpers
    private boolean isValidUser(final CustomUser user) {
        if (user == null) {
            LOGGER.warn("Authorization check attempted with null user");
            return false;
        }
        return true;
    }

    private boolean isValidEntity(final Object entity) {
        return entity != null;
    }

    // -- Ownership check helpers
    private boolean isDoctorOwner(@NotNull final CustomUser user, @NotNull final Doctor doctor) {
        return user.isDoctor() && doctor.getId().equals(user.getDoctor_id());
    }

    private boolean isPatientOwner(@NotNull final CustomUser user, @NotNull final Patient patient) {
        return user.isPatient() && patient.getId().equals(user.getPatient_id());
    }

    private boolean isAppointmentDoctorOwner(@NotNull final CustomUser user, @NotNull final Appointment appointment) {
        return user.isDoctor() && appointment.getDoctor().getId().equals(user.getDoctor_id());
    }

    private boolean isAppointmentPatientOwner(@NotNull final CustomUser user, @NotNull final Appointment appointment) {
        return user.isPatient() && appointment.getPatient().getId().equals(user.getPatient_id());
    }

    private boolean isPrescriptionDoctorOwner(@NotNull final CustomUser user, @NotNull final Prescription prescription) {
        return user.isDoctor() && prescription.getAppointment().getDoctor().getId().equals(user.getDoctor_id());
    }

    private boolean isPrescriptionPatientOwner(@NotNull final CustomUser user, @NotNull final Prescription prescription) {
        return user.isPatient() && prescription.getAppointment().getPatient().getId().equals(user.getPatient_id());
    }

    // -- Core authorization logic
    private boolean canUpdateOrDeleteAppointment(@NotNull final CustomUser user, final Appointment appointment) {
        if (!this.isValidEntity(appointment)) return false;

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return this.isAppointmentDoctorOwner(user, appointment);

        return false;
    }

    private boolean canUpdateOrDeletePrescription(@NotNull final CustomUser user, final Prescription prescription) {
        if (!this.isValidEntity(prescription)) return false;

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return this.isPrescriptionDoctorOwner(user, prescription);

        return false;
    }

    private boolean canUpdateDoctor(@NotNull final CustomUser user, final Doctor doctor) {
        if (!this.isValidEntity(doctor)) return false;

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return this.isDoctorOwner(user, doctor);

        return false;
    }

    private boolean canUpdatePatient(@NotNull final CustomUser user, final Patient patient) {
        if (!this.isValidEntity(patient)) return false;

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return true;
        if (user.isPatient()) return this.isPatientOwner(user, patient);

        return false;
    }

    // -- Delete authorization (admin only)
    public boolean canDeleteDoctor(@NotNull final CustomUser user, final Doctor doctor) {
        return this.isValidEntity(doctor) && user.isAdmin();
    }

    public boolean canDeletePatient(@NotNull final CustomUser user, final Patient patient) {
        return this.isValidEntity(patient) && user.isAdmin();
    }

    // -- Create authorization
    public boolean canUpdateProfileDoctor(final CustomUser user){
        if(!this.isValidUser(user)) return false;

        final boolean canUpdateProfile = user.isDoctor();
        LOGGER.debug("User {} canUpdateProfileDoctor: {}", user.getUsername(), canUpdateProfile);
        return canUpdateProfile;
    }

    public boolean canUpdateProfilePatient(final CustomUser user){
        if(!this.isValidUser(user)) return false;

        final boolean canUpdateProfile = user.isPatient();
        LOGGER.debug("User {} canUpdateProfilePatient: {}", user.getUsername(), canUpdateProfile);
        return canUpdateProfile;
    }

    public boolean canAccessEditPageDoctor(final CustomUser user, @NotNull final Integer doctorId){
        if(!this.isValidUser(user)) return false;

        // check if doctor exists, else return 404
        this.getDoctorById(doctorId);

        final boolean canAccessEditPage = user.isAdmin();
        LOGGER.debug("User {} canAccessEditPageDoctor: {}", user.getUsername(), canAccessEditPage);
        return canAccessEditPage;
    }

    public boolean canAccessEditPagePatient(final CustomUser user, @NotNull final Integer patientId){
        if(!this.isValidUser(user)) return false;

        // check if patient exists, else return 404
        this.getPatientById(patientId);

        final boolean canAccessEditPage = user.isAdmin() || user.isDoctor();
        LOGGER.debug("User {} canAccessEditPagePatient: {}", user.getUsername(), canAccessEditPage);
        return canAccessEditPage;
    }

    public boolean canCreateDoctor(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canCreate = user.isAdmin();
        LOGGER.debug("User {} canCreateDoctor: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    public boolean canCreatePatient(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canCreate = user.isAdmin() || user.isDoctor();
        LOGGER.debug("User {} canCreatePatient: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    public boolean canCreateAppointment(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canCreate = user.isAdmin() || user.isDoctor() || user.isPatient();
        LOGGER.debug("User {} canCreateAppointment: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    public boolean canCreatePrescription(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canCreate = user.isAdmin() || user.isDoctor();
        LOGGER.debug("User {} canCreatePrescription: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    // -- Read authorization
    public boolean canReadDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        if (!this.isValidUser(user)) return false;

        final Doctor doctor = this.getDoctorById(doctorId);

        if (user.isAdmin() || user.isPatient()) {
            LOGGER.debug("User {} canReadDoctor {}: true (admin/patient)", user.getUsername(), doctorId);
            return true;
        }
        if (user.isDoctor()) {
            final boolean canRead = this.isDoctorOwner(user, doctor);
            LOGGER.debug("User {} canReadDoctor {}: {} (ownership check)", user.getUsername(), doctorId, canRead);
            return canRead;
        }

        LOGGER.debug("User {} canReadDoctor {}: false", user.getUsername(), doctorId);
        return false;
    }

    public boolean canReadPatient(final CustomUser user, @NotNull final Integer patientId) {
        if (!this.isValidUser(user)) return false;

        final Patient patient = this.getPatientById(patientId);

        if (user.isAdmin() || user.isDoctor()) {
            LOGGER.debug("User {} canReadPatient {}: true (admin/doctor)", user.getUsername(), patientId);
            return true;
        }
        if (user.isPatient()) {
            final boolean canRead = this.isPatientOwner(user, patient);
            LOGGER.debug("User {} canReadPatient {}: {} (ownership check)", user.getUsername(), patientId, canRead);
            return canRead;
        }

        LOGGER.debug("User {} canReadPatient {}: false", user.getUsername(), patientId);
        return false;
    }

    public boolean canReadAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        if (!this.isValidUser(user)) return false;

        final Appointment appointment = this.getAppointmentById(appointmentId);

        if (user.isAdmin()) {
            LOGGER.debug("User {} canReadAppointment {}: true (admin)", user.getUsername(), appointmentId);
            return true;
        }
        if (user.isDoctor()) {
            final boolean canRead = this.isAppointmentDoctorOwner(user, appointment);
            LOGGER.debug("User {} canReadAppointment {}: {} (doctor ownership)", user.getUsername(), appointmentId, canRead);
            return canRead;
        }
        if (user.isPatient()) {
            final boolean canRead = this.isAppointmentPatientOwner(user, appointment);
            LOGGER.debug("User {} canReadAppointment {}: {} (patient ownership)", user.getUsername(), appointmentId, canRead);
            return canRead;
        }

        LOGGER.debug("User {} canReadAppointment {}: false", user.getUsername(), appointmentId);
        return false;
    }

    public boolean canReadPrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        if (!this.isValidUser(user)) return false;

        final Prescription prescription = this.getPrescriptionById(prescriptionId);

        if (user.isAdmin()) {
            LOGGER.debug("User {} canReadPrescription {}: true (admin)", user.getUsername(), prescriptionId);
            return true;
        }
        if (user.isDoctor()) {
            final boolean canRead = this.isPrescriptionDoctorOwner(user, prescription);
            LOGGER.debug("User {} canReadPrescription {}: {} (doctor ownership)", user.getUsername(), prescriptionId, canRead);
            return canRead;
        }
        if (user.isPatient()) {
            final boolean canRead = this.isPrescriptionPatientOwner(user, prescription);
            LOGGER.debug("User {} canReadPrescription {}: {} (patient ownership)", user.getUsername(), prescriptionId, canRead);
            return canRead;
        }

        LOGGER.debug("User {} canReadPrescription {}: false", user.getUsername(), prescriptionId);
        return false;
    }

    public boolean canReadAllPatients(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canRead = user.isAdmin() || user.isDoctor() || user.isPatient();
        LOGGER.debug("User {} canReadAllPatients: {}", user.getUsername(), canRead);
        return canRead;
    }

    public boolean canReadAllPatientsPage(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canRead = user.isAdmin() || user.isDoctor();
        LOGGER.debug("User {} canReadAllPatients: {}", user.getUsername(), canRead);
        return canRead;
    }

    public boolean canReadAllDoctors(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canRead = user.isAdmin() || user.isPatient() || user.isDoctor();
        LOGGER.debug("User {} canReadAllDoctors: {}", user.getUsername(), canRead);
        return canRead;
    }

    public boolean canReadAllAppointments(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canRead = user.isAdmin() || user.isDoctor() || user.isPatient();
        LOGGER.debug("User {} canReadAllAppointments: {}", user.getUsername(), canRead);
        return canRead;
    }

    // -- Update authorization by ID
    public boolean canUpdateDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdate = this.canUpdateDoctor(user, this.getDoctorById(doctorId));
        LOGGER.debug("User {} canUpdateDoctor {}: {}", user.getUsername(), doctorId, canUpdate);
        return canUpdate;
    }

    public boolean canUpdatePatient(final CustomUser user, @NotNull final Integer patientId) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdate = this.canUpdatePatient(user, this.getPatientById(patientId));
        LOGGER.debug("User {} canUpdatePatient {}: {}", user.getUsername(), patientId, canUpdate);
        return canUpdate;
    }

    public boolean canUpdateAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdate = this.canUpdateOrDeleteAppointment(user, this.getAppointmentById(appointmentId));
        LOGGER.debug("User {} canUpdateAppointment {}: {}", user.getUsername(), appointmentId, canUpdate);
        return canUpdate;
    }

    public boolean canUpdatePrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdate = this.canUpdateOrDeletePrescription(user, this.getPrescriptionById(prescriptionId));
        LOGGER.debug("User {} canUpdatePrescription {}: {}", user.getUsername(), prescriptionId, canUpdate);
        return canUpdate;
    }

    // -- Delete authorization by ID
    public boolean canDeleteDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        if (!this.isValidUser(user)) return false;

        final boolean canDelete = this.canDeleteDoctor(user, this.getDoctorById(doctorId));
        LOGGER.debug("User {} canDeleteDoctor {}: {}", user.getUsername(), doctorId, canDelete);
        return canDelete;
    }

    public boolean canDeletePatient(final CustomUser user, @NotNull final Integer patientId) {
        if (!this.isValidUser(user)) return false;

        final boolean canDelete = this.canDeletePatient(user, this.getPatientById(patientId));
        LOGGER.debug("User {} canDeletePatient {}: {}", user.getUsername(), patientId, canDelete);
        return canDelete;
    }

    public boolean canDeleteAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        if (!this.isValidUser(user)) return false;

        final boolean canDelete = this.canUpdateOrDeleteAppointment(user, this.getAppointmentById(appointmentId));
        LOGGER.debug("User {} canDeleteAppointment {}: {}", user.getUsername(), appointmentId, canDelete);
        return canDelete;
    }

    public boolean canDeletePrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        if (!this.isValidUser(user)) return false;

        final boolean canDelete = this.canUpdateOrDeletePrescription(user, this.getPrescriptionById(prescriptionId));
        LOGGER.debug("User {} canDeletePrescription {}: {}", user.getUsername(), prescriptionId, canDelete);
        return canDelete;
    }
}