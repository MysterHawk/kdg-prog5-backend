package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.helpers.DateTimeHelper;
import be.kdg.prog5.hcs.helpers.SecurityHelper;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.AppointmentMapper;
import jakarta.transaction.Transactional;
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
import java.util.function.Function;

import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.*;
import static be.kdg.prog5.hcs.constants.TestUsers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the AppointmentService class.
 */
@SpringBootTest
@ActiveProfiles("test")
@SuppressWarnings("PMD.TooManyMethods")
class AppointmentServiceTest {
    /**
     * Service for managing appointments
     */
    @Autowired
    private AppointmentService appSvc;
    /**
     * Repository for managing appointment data persistence
     */
    @Autowired
    private AppointmentRepository appRepo;

    /**
     * Mapper for converting between Appointment and AppointmentDto
     */
    @Autowired
    private AppointmentMapper appMapper;

    /**
     * Helper class for test setup and utilities
     */
    @Autowired
    private TestHelper testHelper;

    /**
     * Helper class for managing security-related operations
     */
    @Autowired
    private SecurityHelper securityHelper;

    /**
     * List of appointments created for testing
     */
    private List<Appointment> appointments;
    /**
     * List of doctors created for testing
     */
    private List<Doctor> doctors;
    /**
     * List of patients created for testing
     */
    private List<Patient> patients;

    /**
     * Constructor for AppointmentServiceTest
     */
    public AppointmentServiceTest() {
        appointments = new ArrayList<>();
        doctors = new ArrayList<>();
        patients = new ArrayList<>();
    }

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
    private List<AppointmentDto> searchAppointments(final String searchTerm) {
        // Act
        return this.appSvc.searchAppointments(
                searchTerm,
                this.securityHelper.getUserRole(),
                this.securityHelper.getUserDoctorId(),
                this.securityHelper.getUserPatientId()
        );
    }

    private AppointmentDto getAppointmentById(final Integer appointmentId) {
        return this.appSvc.getAppointmentById(
                appointmentId,
                this.securityHelper.getUserRole(),
                this.securityHelper.getUserDoctorId(),
                this.securityHelper.getUserPatientId()
        );
    }

    private void assertAppointments(final List<AppointmentDto> expected, final List<AppointmentDto> actual, final Integer actualSize, final String description) {
        assertAll(description,
                () -> assertNotNull(expected, "The expected appointments should not be null"),
                () -> assertFalse(expected.isEmpty(), "The expected appointments should not be empty"),
                () -> assertNotNull(actual, "The actual appointments should not be null"),
                () -> assertFalse(actual.isEmpty(), "The actual appointments should not be empty"),
                () -> assertEquals(actualSize, actual.size(),
                        "The number of appointments should be " + TOTAL_APPOINTMENTS + " but was " + actual.size()),
                () -> assertEquals(new HashSet<>(expected), new HashSet<>(actual),
                        "The appointments should be equal")
        );
    }

    private void assertEmptyAppointments(final List<AppointmentDto> expected, final List<AppointmentDto> actual, final String description) {
        assertAll(description,
                () -> assertNotNull(expected, "The expected appointments should not be null"),
                () -> assertTrue(expected.isEmpty(), "The expected appointments should be empty"),
                () -> assertNotNull(actual, "The actual appointments should not be null"),
                () -> assertTrue(actual.isEmpty(), "The actual appointments should be empty"),
                () -> assertEquals(expected, actual, "The appointments should be both empty and equal")
        );
    }

    private void assertAppointmentNotFound(final Integer appointmentId) {
        assertThrows(NotFoundException.class,
                () -> this.getAppointmentById(appointmentId),
                "Appointment with ID " + appointmentId + " should not be found");
    }

    private void assertAppointmentFound(final Integer appointmentId) {
        assertDoesNotThrow(() -> {
            final AppointmentDto appointmentFound = this.getAppointmentById(appointmentId);
            assertNotNull(appointmentFound, "The appointment should not be null");
            assertEquals(appointmentFound.getId(), appointmentId, "The appointment id should be " + appointmentId + " but was " + appointmentFound.getId());
        });
    }

    private void assertAccessToAppointments(final List<Appointment> listApp, final Function<Integer, Executable> appAssertion) {
        final List<Executable> assertions = new ArrayList<>();

        // Pre-checks
        assertions.add(() -> assertNotNull(listApp, "The list of appointments should not be null"));
        assertions.add(() -> assertFalse(listApp.isEmpty(), "The list of appointments should not be empty"));

        // Dynamic checks
        assertions.addAll(listApp.stream()
                .map(app -> appAssertion.apply(app.getId()))
                .toList());

        // Run all assertions at once
        assertAll(assertions);
    }


    // - Admin tests on search Appointments

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotSearchAppointmentsWithNullParameters() {
        // arrange and act
        final Executable action = () -> this.searchAppointments(null);
        // Assert
        assertThrows(ConstraintViolationException.class, action);
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentsAsAdmin() {
        // Arrange
        final List<AppointmentDto> expected = this.appRepo.findAll()
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments("");
        // Assert
        this.assertAppointments(expected, actual, TOTAL_APPOINTMENTS, "Admin should find all appointments");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        // get all appointments by patient name
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientName(patient.getName())
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getName());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Admin should find appointments by patient name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.get(1);
        // get all appointments by patient surname
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientSurname(patient.getSurname())
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_SECOND_PATIENT, "Admin should find appointments by patient surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getLast();
        // get all appointments by patient email
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientEmail(patient.getEmail())
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getEmail());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_THIRD_PATIENT, "Admin should find appointments by patient email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by doctor name
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorName(doctor.getName())
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getName());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Admin should find appointments by doctor name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.get(1);
        // get all appointments by doctor surname
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorSurname(doctor.getSurname())
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Admin should find appointments by doctor surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.get(2);
        // get all appointments by doctor email
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorEmail(doctor.getEmail())
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getEmail());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Admin should find appointments by doctor email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        // get all appointments by the patient full name
        final List<AppointmentDto> expected = this.appRepo
                .findAllByPatientNameAndPatientSurname(patient.getName(), patient.getSurname())
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Admin should find appointments by patient full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by doctor full name
        final List<AppointmentDto> expected = this.appRepo
                .findAllByDoctorNameAndDoctorSurname(doctor.getName(), doctor.getSurname())
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Admin should find appointments by doctor full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsAdmin() {
        // Arrange
        final String date = DateTimeHelper.getCurrentDate();
        // get all appointments by date (dd-mm-YYYY)
        final List<AppointmentDto> expected = this.appRepo.findByDateAppointment(date)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(date);
        // Assert
        this.assertAppointments(expected, actual, TOTAL_APPOINTMENTS, "Admin should find appointments by current date");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsAdmin() {
        // Arrange
        final String year = DateTimeHelper.getCurrentYear();
        // get all appointments by year (YYYY)
        final List<AppointmentDto> expected = this.appRepo.findByYear(year)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(year);
        // Assert
        this.assertAppointments(expected, actual, TOTAL_APPOINTMENTS, "Admin should find appointments by current year");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsAdmin() {
        // Arrange
        final String time = DateTimeHelper.getCurrentTime();
        // get all appointments by time (hh:mm)
        final List<AppointmentDto> expected = this.appRepo.findByTime(time)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(time);
        // Assert
        this.assertAppointments(expected, actual, TOTAL_APPOINTMENTS, "Admin should find appointments by current time");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsAdmin() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        // get all appointments by location
        final List<AppointmentDto> expected = this.appRepo.findByLocation(location)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(location);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENT_PER_LOCATION, "Admin should find appointments by location");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsAdmin() {
        // Arrange
        final List<AppointmentDto> expected = this.appRepo.searchAllAppointments("zxczxc")
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> emptyAppointments = this.searchAppointments("zxczxc");
        // Assert
        this.assertEmptyAppointments(expected, emptyAppointments, "Admin should not find an appointment");
    }

    // -- Doctor tests on searching appointments --

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentConnectedToDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all the doctor's appointments
        final List<AppointmentDto> expected = this.appRepo.getAppointmentByDoctor(doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments("");
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find all connected appointments");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        // get all doctor's appointments with the patient name
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientNameAndDoctor(patient.getName(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getName());
        // Assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Doctor should find appointments by patient name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();
        // get all doctor's appointments with the patient name (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientNameAndDoctor(patient.getName(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getName());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by patient name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        // get all doctor's appointments with the patient surname
        final List<AppointmentDto> expected = this.appRepo
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getSurname());
        // Assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Doctor should find appointments by patient surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();
        // get all doctor's appointments with patient surname (not present)
        final List<AppointmentDto> expected = this.appRepo
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getSurname());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by patient surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        // get all doctor's appointments with patient email
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getEmail());
        // Assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Doctor should find appointments by patient email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();
        // get all doctor's appointments with patient email (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getEmail());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by patient email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all doctor's appointments by doctor name
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorNameAndDoctor(doctor.getName(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getName());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by doctor name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();
        // get all doctor's appointments by another doctor's name (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorNameAndDoctor(anotherDoctor.getName(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(anotherDoctor.getName());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by doctor name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all doctor's appointments by doctor surname
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorSurnameAndDoctor(doctor.getSurname(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by doctor surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();
        // get all doctor's appointments by another doctor's surname (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorSurnameAndDoctor(anotherDoctor.getSurname(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(anotherDoctor.getSurname());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by doctor surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all doctor's appointments by doctor email
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorEmailAndDoctor(doctor.getEmail(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getEmail());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by doctor email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();
        // get all doctor's appointments by another doctor's email (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorEmailAndDoctor(anotherDoctor.getEmail(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(anotherDoctor.getEmail());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by doctor email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        // get all doctor's appointments by the patient's full name
        final List<AppointmentDto> expected = this.appRepo
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());
        // Assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Doctor should find appointments by patient full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();
        // get all doctor's appointments by the patient's full name (not present)
        final List<AppointmentDto> expected = this.appRepo
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by patient full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all doctor's appointments by the doctor's full name
        final List<AppointmentDto> expected = this.appRepo
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(doctor.getName(), doctor.getSurname(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by doctor full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();
        // get all doctor's appointments by another doctor's full name (not present)
        final List<AppointmentDto> expected = this.appRepo
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(anotherDoctor.getName(), anotherDoctor.getSurname(), doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(anotherDoctor.getName() + " " + anotherDoctor.getSurname());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments of another doctor full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsDoctor() {
        // Arrange
        final String date = DateTimeHelper.getCurrentDate();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by current date (dd-mm-YYYY) for the doctor
        final List<AppointmentDto> expected = this.appRepo.findByDateAppointmentAndDoctor(date, doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(date);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by current date");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsDoctor() {
        // Arrange
        final String year = DateTimeHelper.getCurrentYear();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by current year (YYYY) for the doctor
        final List<AppointmentDto> expected = this.appRepo.findByYearAndDoctor(year, doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(year);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by current year");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsDoctor() {
        // Arrange
        final String time = DateTimeHelper.getCurrentTime();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by current time (hh:mm) for the doctor
        final List<AppointmentDto> expected = this.appRepo.findByTimeAndDoctor(time, doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(time);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by current time");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by location for the doctor
        final List<AppointmentDto> expected = this.appRepo.findByLocationAndDoctor(location, doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(location);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENT_PER_LOCATION, "Doctor should find appointments by location");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getLast().getLocation();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by location for the doctor (not present)
        final List<AppointmentDto> expected = this.appRepo.findByLocationAndDoctor(location, doctor)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments(location);
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by location");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsDoctor() {
        // Act
        final List<AppointmentDto> actual = this.searchAppointments("xasd1231231");
        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
    }

    // -- Patient tests on appointment search --

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentConnectedToPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        // get all the patient's appointments
        final List<AppointmentDto> expected = this.appRepo.getAppointmentByPatient(patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // Act
        final List<AppointmentDto> actual = this.searchAppointments("");
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find all connected appointments");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        // get all patient's appointments by patient name
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientNameAndPatient(patient.getName(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getName());
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by patient name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();
        // get all patient's appointments by another patient's name (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientNameAndPatient(anotherPatient.getName(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(anotherPatient.getName());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another patient name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        // get all patient's appointments by patient surname
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientSurnameAndPatient(patient.getSurname(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getSurname());
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by patient surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientSurnameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();
        // get all patient's appointments by another patient's surname (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientSurnameAndPatient(anotherPatient.getSurname(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(anotherPatient.getSurname());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another patient surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        // get all patient's appointments by patient email
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientEmailAndPatient(patient.getEmail(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getEmail());
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by patient email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientEmailAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();
        // get all patient's appointments by another patient's email (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientEmailAndPatient(anotherPatient.getEmail(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(anotherPatient.getEmail());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another patient email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();
        // get all patient's appointments by doctor name
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorNameAndPatient(doctor.getName(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getName());
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by doctor name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();
        // get all patient's appointments by another doctor's name (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorNameAndPatient(doctor.getName(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getName());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another doctor name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();
        // get all patient's appointments by doctor surname
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getSurname());
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by doctor surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorSurnameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();
        // get all patient's appointments by another doctor's surname (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getSurname());
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another doctor surname");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();
        // get all patient's appointments by doctor email
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getEmail());
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by doctor email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorEmailAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();
        // get all patient's appointments by another doctor's email (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getEmail());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another doctor email");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        // get all patient's appointments by the patient full name
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientNameAndPatientSurnameAndPatient(patient.getName(), patient.getSurname(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by patient full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientFullNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();
        // get all patient's appointments by another patient's full name (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByPatientNameAndPatientSurnameAndPatient(anotherPatient.getName(), anotherPatient.getSurname(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(anotherPatient.getName() + " " + anotherPatient.getSurname());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another patient full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();
        // get all patient's appointments by the doctor's full name
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by doctor full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorFullNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();
        // get all patient's appointments by another doctor's full name (not present)
        final List<AppointmentDto> expected = this.appRepo.findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another doctor full name");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsPatient() {
        // arrange
        final String date = DateTimeHelper.getCurrentDate();
        final Patient patient = this.patients.getFirst();
        // get all appointments by the current date (dd-mm-YYYY) for the patient
        final List<AppointmentDto> expected = this.appRepo.findByDateAppointmentAndPatient(date, patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(date);
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by current date");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsPatient() {
        // arrange
        final String year = DateTimeHelper.getCurrentYear();
        final Patient patient = this.patients.getFirst();
        // get all appointments by the current year (YYYY) for the patient
        final List<AppointmentDto> expected = this.appRepo.findByYearAndPatient(year, patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(year);
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by current year");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsPatient() {
        // arrange
        final String time = DateTimeHelper.getCurrentTime();
        final Patient patient = this.patients.getFirst();
        // get all appointments by current time (hh:mm) for the patient
        final List<AppointmentDto> expected = this.appRepo.findByTimeAndPatient(time, patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(time);
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by current time");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsPatient() {
        // arrange
        final String location = this.appointments.getFirst().getLocation();
        final Patient patient = this.patients.getFirst();
        // get all appointments by location for the patient
        final List<AppointmentDto> expected = this.appRepo.findByLocationAndPatient(location, patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(location);
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by location");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByLocationAsPatient() {
        // arrange
        final String location = this.appointments.getLast().getLocation();
        final Patient patient = this.patients.getFirst();
        // get all appointments by location for the patient (not present)
        final List<AppointmentDto> expected = this.appRepo.findByLocationAndPatient(location, patient)
                .stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();
        // act
        final List<AppointmentDto> actual = this.searchAppointments(location);
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by location");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsPatient() {
        // Act
        final List<AppointmentDto> actual = this.searchAppointments("qqwe123123");
        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
    }

    @Test
    void shouldThrowConstraintViolationIfSearchAppointmentsWhenUserNotLoggedIn() {
        // Arrange
        SecurityContextHolder.clearContext();
        // Act
        final Executable action = () -> this.appSvc.searchAppointments(
                "",
                null,
                null,
                null
        );
        // Assert
        assertThrows(ConstraintViolationException.class, action);
    }

    // -- Tests for getting appointment by ID --

    @Test
    void shouldThrowConstraintViolationIfUserNotLoggedInWhenGettingAppointmentById() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        final Executable action = () -> this.appSvc.getAppointmentById(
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
                this.appointments.stream().map(app -> () -> assertAppointmentFound(app.getId()))
        );
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAllowDoctorToFetchOwnAppointments() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> doctorApps = this.appointments.stream()
                .filter(app -> app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAccessToAppointments(doctorApps, id -> () -> assertAppointmentFound(id));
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
        assertAccessToAppointments(otherAppointments, id -> () -> assertAppointmentNotFound(id));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAllowPatientToFetchOwnAppointments() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final List<Appointment> patientApps = this.appointments.stream()
                .filter(app -> app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAccessToAppointments(patientApps, id -> () -> assertAppointmentFound(id));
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
        assertAccessToAppointments(otherAppointments, id -> () -> assertAppointmentNotFound(id));
    }
}