package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static be.kdg.prog5.hcs.TestHelper.*;
import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AppointmentServiceTest {
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private TestHelper testHelper;

    private List<Appointment> appointments = new ArrayList<>();
    private List<Doctor> doctors = new ArrayList<>();
    private List<Patient> patients = new ArrayList<>();

    @BeforeEach
    void setUp() {
        this.patients = this.testHelper.createPatients();
        this.doctors = this.testHelper.createDoctors();
        this.testHelper.createUserAdmin();
        this.appointments = this.testHelper.createAppointments(this.doctors, this.patients);
    }

    @AfterEach
    void tearDown() {
        this.testHelper.cleanUp();
    }

    // helper functions
    private List<Appointment> searchAppointments(final String searchTerm) {
        // arrange
        final CustomUser userDetails = this.testHelper.getLoggedInUser();
        // Act
        return this.appointmentService.searchAppointments(
                searchTerm,
                userDetails.getRole(),
                userDetails.getDoctorId(),
                userDetails.getPatientId()
        );
    }

    private Appointment getAppointmentById(final Integer appointmentId) {
        final CustomUser userDetails = this.testHelper.getLoggedInUser();

        return this.appointmentService.getAppointmentById(
                appointmentId,
                userDetails.getRole(),
                userDetails.getDoctorId(),
                userDetails.getPatientId()
        );
    }

    // - Admin tests on search Appointments

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotSearchAppointmentsWithNullParameters() {
        // arrange & act
        final Executable action = () -> this.searchAppointments(null);
        // Assert
        assertThrows(ConstraintViolationException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentsAsAdmin() {
        // Arrange
        final List<Appointment> toBeFound = this.appointmentRepository.findAll();
        // Act
        final List<Appointment> allAppointments = this.searchAppointments("");
        // Assert
        assertEquals(TOTAL_APPOINTMENTS, allAppointments.size(), "The number of appointments should be " + TOTAL_APPOINTMENTS + " but was " + allAppointments.size());
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(allAppointments), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findAllByPatientName(patient.getName());

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.get(1);

        final List<Appointment> expected = this.appointmentRepository.findAllByPatientSurname(patient.getSurname());

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_SECOND_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_SECOND_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getLast();

        final List<Appointment> expected = this.appointmentRepository.findAllByPatientEmail(patient.getEmail());

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(APPOINTMENTS_THIRD_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_THIRD_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorName(doctor.getName());

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.get(1);

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorSurname(doctor.getSurname());

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.get(2);

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmail(doctor.getEmail());

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatientSurname(patient.getName(), patient.getSurname());

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorNameAndDoctorSurname(doctor.getName(), doctor.getSurname());

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsAdmin() {
        // Arrange
        final String date = this.testHelper.getCurrentDate();

        final List<Appointment> expected = this.appointmentRepository.findByDateAppointment(date);

        // Act
        final List<Appointment> actual = this.searchAppointments(date);

        // Assert
        assertEquals(TOTAL_APPOINTMENTS, actual.size(), "The number of appointments should be " + TOTAL_APPOINTMENTS + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsAdmin() {
        // Arrange
        final String year = this.testHelper.getCurrentYear();

        final List<Appointment> expected = this.appointmentRepository.findByYear(year);

        // Act
        final List<Appointment> actual = this.searchAppointments(year);

        // Assert
        assertEquals(TOTAL_APPOINTMENTS, actual.size(), "The number of appointments should be " + TOTAL_APPOINTMENTS + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsAdmin() {
        // Arrange
        final String time = this.testHelper.getCurrentTime();

        final List<Appointment> expected = this.appointmentRepository.findByTime(time);

        // Act
        final List<Appointment> actual = this.searchAppointments(time);

        // Assert
        assertEquals(TOTAL_APPOINTMENTS, actual.size(), "The number of appointments should be " + TOTAL_APPOINTMENTS + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsAdmin() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();

        final List<Appointment> expected = this.appointmentRepository.findByLocation(location);

        // Act
        final List<Appointment> actual = this.searchAppointments(location);

        // Assert
        assertEquals(APPOINTMENT_PER_LOCATION, actual.size(), "The number of appointments should be " + APPOINTMENT_PER_LOCATION + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsAdmin() {
        // Act
        final List<Appointment> emptyAppointments = this.searchAppointments("asd");

        // Assert
        assertTrue(emptyAppointments.isEmpty(), "The appointments should be empty");
    }

    // -- Doctor tests on searching appointments --

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentConnectedToDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> toBeFound = this.appointmentRepository.getAppointmentByDoctor(doctor);

        // Act
        final List<Appointment> appointments = this.searchAppointments("");

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, appointments.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + appointments.size());
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(appointments), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        // Get the appointments from the repository related to a patient name and doctor to be compared
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndDoctor(patient.getName(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();

        // Get the appointments from the repository related to a patient name and doctor to be compared
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndDoctor(patient.getName(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getSurname());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();

        final List<Appointment> expected = this.appointmentRepository.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getEmail());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndDoctor(doctor.getName(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndDoctor(anotherDoctor.getName(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(anotherDoctor.getName());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorSurnameAndDoctor(doctor.getSurname(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorSurnameAndDoctor(anotherDoctor.getSurname(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(anotherDoctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmailAndDoctor(doctor.getEmail(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmailAndDoctor(anotherDoctor.getEmail(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(anotherDoctor.getEmail());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(doctor.getName(), doctor.getSurname(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(anotherDoctor.getName(), anotherDoctor.getSurname(), doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(anotherDoctor.getName() + " " + anotherDoctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsDoctor() {
        // Arrange
        final String date = this.testHelper.getCurrentDate();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByDateAppointmentAndDoctor(date, doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(date);

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsDoctor() {
        // Arrange
        final String year = this.testHelper.getCurrentYear();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByYearAndDoctor(year, doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(year);

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsDoctor() {
        // Arrange
        final String time = this.testHelper.getCurrentTime();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByTimeAndDoctor(time, doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(time);

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size(), "The number of appointments should be " + APPOINTMENTS_PER_DOCTOR + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByLocationAndDoctor(location, doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(location);

        // Assert
        assertEquals(APPOINTMENT_PER_LOCATION, actual.size(), "The number of appointments should be " + APPOINTMENT_PER_LOCATION + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getLast().getLocation();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByLocationAndDoctor(location, doctor);

        // Act
        final List<Appointment> actual = this.searchAppointments(location);

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsDoctor() {
        // Act
        final List<Appointment> appointments = this.searchAppointments("asd");

        // Assert
        assertTrue(appointments.isEmpty(), "The appointments should be empty");
    }

    // -- Patient tests on appointment search --

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentConnectedToPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> toBeFound = this.appointmentRepository
                .getAppointmentByPatient(patient);

        // Act
        final List<Appointment> appointments = this.searchAppointments("");

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, appointments.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + appointments.size());
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(appointments), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndPatient(patient.getName(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatient(anotherPatient.getName(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(anotherPatient.getName());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientSurnameAndPatient(patient.getSurname(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientSurnameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientSurnameAndPatient(anotherPatient.getSurname(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(anotherPatient.getSurname());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientEmailAndPatient(patient.getEmail(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientEmailAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientEmailAndPatient(anotherPatient.getEmail(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(anotherPatient.getEmail());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorSurnameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorEmailAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();

        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getEmail());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndPatient(patient.getName(), patient.getSurname(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientFullNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndPatient(anotherPatient.getName(), anotherPatient.getSurname(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(anotherPatient.getName() + " " + anotherPatient.getSurname());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorFullNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();

        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsPatient() {
        // Arrange
        final String date = this.testHelper.getCurrentDate();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByDateAppointmentAndPatient(date, patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(date);

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsPatient() {
        // Arrange
        final String year = this.testHelper.getCurrentYear();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByYearAndPatient(year, patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(year);

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsPatient() {
        // Arrange
        final String time = this.testHelper.getCurrentTime();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByTimeAndPatient(time, patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(time);

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size(), "The number of appointments should be " + APPOINTMENTS_FIRST_PATIENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsPatient() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByLocationAndPatient(location, patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(location);

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size(), "The number of appointments should be " + SINGLE_APPOINTMENT + " but was " + actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByLocationAsPatient() {
        // Arrange
        final String location = this.appointments.getLast().getLocation();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = this.appointmentRepository.findByLocationAndPatient(location, patient);

        // Act
        final List<Appointment> actual = this.searchAppointments(location);

        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
        assertEquals(new HashSet<>(expected), new HashSet<>(actual), "The appointments should be equal");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsPatient() {
        // Act
        final List<Appointment> appointments = this.searchAppointments("asd");

        // Assert
        assertTrue(appointments.isEmpty(), "The appointments should be empty");
    }

    @Test
    void shouldThrowConstraintViolationIfSearchAppointmentsWhenUserNotLoggedIn() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        final Executable action = () -> this.appointmentService.searchAppointments(
                "",
                null,
                null,
                null
        );

        // Assert
        assertThrows(ConstraintViolationException.class, action);
    }

    @Test
    void shouldThrowConstraintViolationIfUserNotLoggedInWhenGettingAppointmentById() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        final Executable action = () -> this.appointmentService.getAppointmentById(
                1,
                null,
                null,
                null
        );

        // Assert
        assertThrows(ConstraintViolationException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowNotFoundExceptionWhenAppointmentIdIsZero() {
        // Act
        final Executable action = () -> this.getAppointmentById(0);

        // Assert
        assertThrows(NotFoundException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldBeAbleToFetchAllAppointmentsAsAdmin() {
        // Act & Assert
        assertAll(
                this.appointments.stream()
                        .map(app -> () -> assertDoesNotThrow(() -> {
                            final Appointment appointment = this.getAppointmentById(app.getId());
                            assertNotNull(appointment, "The appointment should not be null");
                            assertEquals(app.getId(), appointment.getId(), "The appointment id should be " + app.getId() + " but was " + appointment.getId());
                        }))
        );
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAllowDoctorToFetchOwnAppointments() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> doctorAppointments = this.appointments.stream()
                .filter(app -> app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAll(
                doctorAppointments.stream()
                        .map(app -> () -> assertDoesNotThrow(() -> {
                            final Appointment appointment = this.getAppointmentById(app.getId());
                            assertNotNull(appointment, "The appointment should not be null");
                            assertEquals(app.getId(), appointment.getId(), "The appointment id should be " + app.getId() + " but was " + appointment.getId());
                        }))
        );
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldDenyDoctorAccessToOthersAppointments() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> otherAppointments = this.appointments.stream()
                .filter(app -> !app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAll(
                otherAppointments.stream()
                        .map(app -> () -> assertThrows(NotFoundException.class,
                                () -> this.getAppointmentById(app.getId()), "The appointment should not be found"))
        );
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAllowPatientToFetchOwnAppointments() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> patientAppointments = this.appointments.stream()
                .filter(app -> app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAll(
                patientAppointments.stream()
                        .map(app -> () -> assertDoesNotThrow(() -> {
                            final Appointment appointment = this.getAppointmentById(app.getId());
                            assertNotNull(appointment, "The appointment should not be null");
                            assertEquals(app.getId(), appointment.getId(), "The appointment id should be " + app.getId() + " but was " + appointment.getId());
                        }))
        );
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldDenyPatientAccessToOthersAppointments() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> otherAppointments = this.appointments.stream()
                .filter(app -> !app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAll(
                otherAppointments.stream()
                        .map(app -> () -> assertThrows(NotFoundException.class,
                                () -> this.getAppointmentById(app.getId())))
        );
    }
}