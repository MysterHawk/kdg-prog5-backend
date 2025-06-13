package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.TOTAL_DOCTORS;
import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.TOTAL_PATIENTS;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the AppointmentRepository class.
 */
@SpringBootTest
@ActiveProfiles("test")
class AppointmentRepositoryTest {
    /**
     * Repository for managing appointment data persistence
     */
    @Autowired
    private AppointmentRepository appRepo;
    /**
     * Repository for managing patient data persistence
     */
    @Autowired
    private PatientRepository patRepo;
    /**
     * Repository for managing doctor data persistence
     */
    @Autowired
    private DoctorRepository docRepo;
    /**
     * Repository for managing prescription data persistence
     */
    @Autowired
    private PrescriptionRepository presRepo;
    /**
     * Helper class for test setup and utilities
     */
    @Autowired
    private TestHelper testHelper;

    /**
     * List of appointments created for testing purposes.
     */
    private List<Appointment> appointments;
    /**
     * List of patients created for testing purposes.
     */
    private List<Patient> patients;
    /**
     * List of doctors created for testing purposes.
     */
    private List<Doctor> doctors;
    /**
     * List of prescriptions created for testing purposes.
     */
    private List<List<Prescription>> listPres;

    /**
     * Constructor for AppointmentRepositoryTest.
     */
    public AppointmentRepositoryTest() {
        appointments = new ArrayList<>();
        patients = new ArrayList<>();
        doctors = new ArrayList<>();
        listPres = new ArrayList<>();
    }

    @BeforeEach
    void setUp() {
        this.patients = this.testHelper.createPatients();
        this.doctors = this.testHelper.createDoctors();
        this.appointments = this.testHelper.createAppointments(this.doctors, this.patients);
        this.listPres = this.testHelper.createPrescriptions(this.appointments);
    }

    @AfterEach
    void tearDown() {
        this.testHelper.cleanUp();
    }

    @Test
    void shouldRetrieveAppointmentWithAssociatedDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Appointment app = this.appRepo.searchAllAppointments(doctor.getName()).getFirst();

        // Assert
        assertEquals(doctor, app.getDoctor(), "should retrieve appointment with associated doctor");
    }

    @Test
    void shouldRetrieveAppointmentWithAssociatedPatient() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        final Appointment app = this.appRepo.searchAllAppointments(doctor.getName()).getFirst();

        // Assert
        assertEquals(patient, app.getPatient(), "should retrieve appointment with associated patient");
    }

    @Test
    void shouldRetrieveAppointmentWithAssociatedPrescriptions() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Prescription> prescriptions = this.listPres.getFirst();
        final Appointment expectedApp = this.appRepo.searchAllAppointments(doctor.getName()).getFirst();

        // Assert
        // Using HashSet because order matters in equals of a list
        assertEquals(new HashSet<>(prescriptions), new HashSet<>(expectedApp.getPrescriptions()),
                "should retrieve appointment with associated prescriptions");
    }

    @Test
    void shouldNotAllowCreationAppointmentWithoutDoctorPatientDateAppointment() {
        // Arrange
        final Appointment invalidApp = new Appointment(
                null,
                null,
                null,
                null,
                null,
                "room 202"
        );

        // Act
        final Executable action = () -> this.appRepo.save(invalidApp);

        // Assert
        assertThrows(DataIntegrityViolationException.class, action, "should not allow creation of appointment without doctor, patient, date or prescriptions");
    }

    @Test
    void shouldDeleteAppointment() {
        // Arrange
        final Appointment appointment = this.appointments.getFirst();
        final Appointment toBeDeleted = this.appRepo.findById(appointment.getId()).orElseThrow();

        // Act
        this.appRepo.delete(toBeDeleted);

        // Assert
        assertAll("Appointment deletion verification",
                () -> assertTrue(this.appRepo.findById(toBeDeleted.getId()).isEmpty(),
                        "should delete appointment"),
                () -> assertTrue(this.presRepo.findByAppointment(toBeDeleted).isEmpty(),
                        "should delete prescriptions associated with appointment"),
                () -> assertEquals(TOTAL_DOCTORS, this.docRepo.findAll().size(),
                        "should not delete associated doctor"),
                () -> assertEquals(TOTAL_PATIENTS, this.patRepo.findAll().size(),
                        "should not delete associated patient")
        );
    }
}
