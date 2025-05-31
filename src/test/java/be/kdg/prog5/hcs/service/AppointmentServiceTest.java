package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.*;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.security.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AppointmentServiceTest {

    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    private final List<Appointment> appointments = new ArrayList<>();
    private final List<User> userDoctors = new ArrayList<>();
    private final List<User> userPatients = new ArrayList<>();
    private User userAdmin;


    @BeforeEach
    void setUp() {
        // users
        this.userPatients.add(
                userService.createNewUser(
                        "john_doe",
                        "pass",
                        "john.doe@example.com",
                        "john",
                        "doe",
                        Gender.MALE,
                        LocalDate.now(),
                        UserRole.PATIENT
                )
        );

        this.userPatients.add(
                userService.createNewUser(
                        "merlin_morroe",
                        "pass",
                        "merlin.morroe@example.com",
                        "Merlin",
                        "Morroe",
                        Gender.FEMALE,
                        LocalDate.now(),
                        UserRole.PATIENT)
        );

        this.userPatients.add(
                userService.createNewUser(
                        "jane_silverstone",
                        "pass",
                        "jane.silverstone@example.com",
                        "Jane",
                        "Silverstone",
                        Gender.OTHER,
                        LocalDate.now(),
                        UserRole.PATIENT)
        );

        // doctors
        this.userDoctors.add(
                userService.createNewUser(
                        "greg_house",
                        "pass",
                        "greg.house@example.com",
                        "Gregory",
                        "House",
                        Gender.MALE,
                        LocalDate.now(),
                        UserRole.DOCTOR)
        );

        this.userDoctors.add(
                userService.createNewUser(
                        "amelia_shepherd",
                        "pass",
                        "amelia.shepherd@example.com",
                        "Amelia",
                        "Shepherd",
                        Gender.FEMALE,
                        LocalDate.now(),
                        UserRole.DOCTOR)
        );

        this.userDoctors.add(
                userService.createNewUser(
                        "alex_karev",
                        "pass",
                        "alex.karev@example.com",
                        "Alex",
                        "Karev",
                        Gender.OTHER,
                        LocalDate.now(),
                        UserRole.DOCTOR)
        );

        this.userDoctors.add(
                userService.createNewUser(
                        "jessica_preston",
                        "pass",
                        "jessica.preston@example.com",
                        "Jessica",
                        "Preston",
                        Gender.FEMALE,
                        LocalDate.now(),
                        UserRole.DOCTOR
                )
        );

        // admins
        this.userAdmin = userService.createNewUser(
                "admin",
                "pass",
                null,
                "sarah",
                "connor",
                Gender.FEMALE,
                LocalDate.now(),
                UserRole.ADMIN
        );

        this.appointments.add(
                appointmentRepository.save(new Appointment(
                                null,
                                this.userDoctors.getFirst().getDoctor(),
                                this.userPatients.getFirst().getPatient(),
                                LocalDateTime.now(),
                                null,
                                "room 202"
                        )
                )
        );

        this.appointments.add(
                appointmentRepository.save(new Appointment(
                                null,
                                this.userDoctors.getFirst().getDoctor(),
                                this.userPatients.get(1).getPatient(),
                                LocalDateTime.now(),
                                null,
                                "room 203"
                        )
                )
        );

        this.appointments.add(
                appointmentRepository.save(new Appointment(
                                null,
                                this.userDoctors.get(1).getDoctor(),
                                this.userPatients.getFirst().getPatient(),
                                LocalDateTime.now(),
                                null,
                                "room 205"
                        )
                )
        );

        this.appointments.add(
                appointmentRepository.save(new Appointment(
                                null,
                                this.userDoctors.get(1).getDoctor(),
                                this.userPatients.get(1).getPatient(),
                                LocalDateTime.now(),
                                null,
                                "room 206"
                        )
                )
        );

        this.appointments.add(
                appointmentRepository.save(new Appointment(
                                null,
                                this.userDoctors.get(2).getDoctor(),
                                this.userPatients.getFirst().getPatient(),
                                LocalDateTime.now(),
                                null,
                                "room 206"
                        )
                )
        );

        this.appointments.add(
                appointmentRepository.save(new Appointment(
                                null,
                                this.userDoctors.get(2).getDoctor(),
                                this.userPatients.getLast().getPatient(),
                                LocalDateTime.now(),
                                null,
                                "room 204"
                        )
                )
        );
    }

    @AfterEach
    void tearDown() {
        appointmentRepository.deleteAll();
        userRepository.deleteAll();
        patientRepository.deleteAll();
        doctorRepository.deleteAll();
    }

    private void loggedInAsAdmin() {
        final CustomUser AdminUserDetails = new CustomUser(
                this.userAdmin.getId(),
                this.userAdmin.getUsername(),
                this.userAdmin.getPassword(),
                this.userAdmin.getRole().getAuthorities(),
                null,
                null,
                this.userAdmin.getRole().toString()
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(AdminUserDetails, null, AdminUserDetails.getAuthorities())
        );
    }

    // - Helper functions -

    private void loggedInAsDoctor() {
        final CustomUser doctorUserDetails = new CustomUser(
                this.userDoctors.getFirst().getId(),
                this.userDoctors.getFirst().getUsername(),
                this.userDoctors.getFirst().getPassword(),
                this.userDoctors.getFirst().getRole().getAuthorities(),
                null,
                this.userDoctors.getFirst().getDoctor().getId(),
                this.userDoctors.getFirst().getRole().toString()
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(doctorUserDetails, null, doctorUserDetails.getAuthorities())
        );
    }

    private void loggedInAsPatient() {
        final CustomUser patientUserDetails = new CustomUser(
                this.userPatients.getFirst().getId(),
                this.userPatients.getFirst().getUsername(),
                this.userPatients.getFirst().getPassword(),
                this.userPatients.getFirst().getRole().getAuthorities(),
                this.userPatients.getFirst().getPatient().getId(),
                null,
                this.userPatients.getFirst().getRole().toString()
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(patientUserDetails, null, patientUserDetails.getAuthorities())
        );
    }

    private String getCurrentDate() {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return LocalDate.now().format(formatter);
    }

    private String getCurrentYear() {
        return String.valueOf(LocalDate.now().getYear());
    }

    private String getCurrentTime() {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return LocalTime.now().format(formatter);
    }

    // - Admin tests on search Appointments

    @Test
    void shouldNotSearchAppointmentsWithNullParameters() {
        // Arrange
        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final Executable action = () -> appointmentService.searchAppointments(null);

        // Assert
        assertThrows(IllegalArgumentException.class, action);
    }

    @Test
    void shouldFindAllAppointmentsAsAdmin() {
        // Arrange
        final List<Appointment> toBeFound = this.appointmentRepository.findAll();

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("");

        // Assert
        assertEquals(6, appointments.size());
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(appointments));
    }

    @Test
    void shouldFindAppointmentsByPatientNameAsAdmin() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository.findAllByPatientName(patient.getName());

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getName());

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientSurnameAsAdmin() {
        // Arrange
        final Patient patient = this.userPatients.get(1).getPatient();

        final List<Appointment> expected = appointmentRepository.findAllByPatientSurname(patient.getSurname());

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientEmailAsAdmin() {
        // Arrange

        final Patient patient = this.userPatients.getLast().getPatient();

        final List<Appointment> expected = appointmentRepository.findAllByPatientEmail(patient.getEmail());

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorName(doctor.getName());

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorSurnameAsAdmin() {
        // Arrange
        final Doctor doctor = this.userDoctors.get(1).getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorSurname(doctor.getSurname());

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorEmailAsAdmin() {
        // Arrange
        final Doctor doctor = this.userDoctors.get(2).getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmail(doctor.getEmail());

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientFullNameAsAdmin() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurname(patient.getName(), patient.getSurname());

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorFullNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurname(doctor.getName(), doctor.getSurname());

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentDateAsAdmin() {
        // Arrange
        final String date = this.getCurrentDate();

        final List<Appointment> expected = appointmentRepository.findByDateAppointment(date);

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(date);

        // Assert
        assertEquals(6, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentYearAsAdmin() {
        // Arrange
        final String year = this.getCurrentYear();

        final List<Appointment> expected = appointmentRepository.findByYear(year);

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(year);

        // Assert
        assertEquals(6, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentTimeAsAdmin() {
        // Arrange
        final String time = this.getCurrentTime();

        final List<Appointment> expected = appointmentRepository.findByTime(time);

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(time);

        // Assert
        assertEquals(6, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByLocationAsAdmin() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();

        final List<Appointment> expected = appointmentRepository.findByLocation(location);

        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }


    @Test
    void shouldNotFindAnAppointmentAsAdmin() {
        // Arrange
        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("asd");

        // Assert
        assertTrue(appointments.isEmpty());
    }

    // -- Doctor tests on searching appointments --

    @Test
    void shouldFindAllAppointmentConnectedToDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> toBeFound = appointmentRepository.getAppointmentByDoctor(doctor);

        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("");

        // Assert
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(appointments));
        assertEquals(2, appointments.size());
    }

    @Test
    void shouldFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getFirst().getPatient();

        // Get the appointments from the repository related to a patient name and doctor to be compared
        final List<Appointment> expected = appointmentRepository.findAllByPatientNameAndDoctor(patient.getName(), doctor);

        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getName());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getLast().getPatient();

        // Get the appointments from the repository related to a patient name and doctor to be compared
        final List<Appointment> expected = appointmentRepository.findAllByPatientNameAndDoctor(patient.getName(), doctor);

        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getName());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getLast().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getLast().getPatient();

        final List<Appointment> expected = appointmentRepository.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getEmail());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final List<Appointment> expected = appointmentRepository.findAllByDoctorNameAndDoctor(doctor.getName(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Doctor anotherDoctor = this.userDoctors.getLast().getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorNameAndDoctor(anotherDoctor.getName(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherDoctor.getName());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final List<Appointment> expected = appointmentRepository.findAllByDoctorSurnameAndDoctor(doctor.getSurname(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Doctor anotherDoctor = this.userDoctors.getLast().getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorSurnameAndDoctor(anotherDoctor.getSurname(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherDoctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmailAndDoctor(doctor.getEmail(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Doctor anotherDoctor = this.userDoctors.getLast().getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmailAndDoctor(anotherDoctor.getEmail(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherDoctor.getEmail());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor);

        //  Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getLast().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor);

        // Simulate logged in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(doctor.getName(), doctor.getSurname(), doctor);

        // Simulate logged in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Doctor anotherDoctor = this.userDoctors.getLast().getDoctor();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(anotherDoctor.getName(), anotherDoctor.getSurname(), doctor);

        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(anotherDoctor.getName() + " " + anotherDoctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentDateAsDoctor() {
        // Arrange
        final String date = this.getCurrentDate();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository.findByDateAppointmentAndDoctor(date, doctor);

        // Simulate login as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(date);

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentYearAsDoctor() {
        // Arrange
        final String year = this.getCurrentYear();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository.findByYearAndDoctor(year, doctor);

        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(year);

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentTimeAsDoctor() {
        // Arrange
        final String time = this.getCurrentTime();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository.findByTimeAndDoctor(time, doctor);

        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(time);

        // Assert
        assertEquals(2, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository.findByLocationAndDoctor(location, doctor);

        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getLast().getLocation();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository.findByLocationAndDoctor(location, doctor);

        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAnAppointmentAsDoctor() {
        // Arrange
        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("asd");

        // Assert
        assertTrue(appointments.isEmpty());
    }

    // -- Patient tests on appointment search --

    @Test
    void shouldFindAllAppointmentConnectedToPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> toBeFound = appointmentRepository
                .getAppointmentByPatient(patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("");

        // Assert
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(appointments));
        assertEquals(3, appointments.size());
    }

    @Test
    void shouldFindAppointmentsByPatientNameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository.findAllByPatientNameAndPatient(patient.getName(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getName());

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByPatientNameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Patient anotherPatient = this.userPatients.getLast().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatient(anotherPatient.getName(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherPatient.getName());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientSurnameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientSurnameAndPatient(patient.getSurname(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByPatientSurnameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Patient anotherPatient = this.userPatients.getLast().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientSurnameAndPatient(anotherPatient.getSurname(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherPatient.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientEmailAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientEmailAndPatient(patient.getEmail(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByPatientEmailAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Patient anotherPatient = this.userPatients.getLast().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientEmailAndPatient(anotherPatient.getEmail(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherPatient.getEmail());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorNameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByDoctorNameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.getLast().getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorSurnameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByDoctorSurnameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.getLast().getDoctor();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorEmailAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByDoctorEmailAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.getLast().getDoctor();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getEmail());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByPatientFullNameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndPatient(patient.getName(), patient.getSurname(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByPatientFullNameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Patient anotherPatient = this.userPatients.getLast().getPatient();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndPatient(anotherPatient.getName(), anotherPatient.getSurname(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(anotherPatient.getName() + " " + anotherPatient.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByDoctorFullNameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByDoctorFullNameAsPatient() {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.getLast().getDoctor();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentDateAsPatient() {
        // Arrange
        final String date = this.getCurrentDate();
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository.findByDateAppointmentAndPatient(date, patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(date);

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentYearAsPatient() {
        // Arrange
        final String year = this.getCurrentYear();
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository.findByYearAndPatient(year, patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(year);

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByCurrentTimeAsPatient() {
        // Arrange
        final String time = this.getCurrentTime();
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository.findByTimeAndPatient(time, patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(time);

        // Assert
        assertEquals(3, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldFindAppointmentsByLocationAsPatient() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository.findByLocationAndPatient(location, patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertEquals(1, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAppointmentsByLocationAsPatient() {
        // Arrange
        final String location = this.appointments.getLast().getLocation();
        final Patient patient = this.userPatients.getFirst().getPatient();

        final List<Appointment> expected = appointmentRepository.findByLocationAndPatient(location, patient);

        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    void shouldNotFindAnAppointmentAsPatient() {
        // Arrange
        // Simulate logged-in as patient
        this.loggedInAsPatient();

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("asd");

        // Assert
        assertTrue(appointments.isEmpty());
    }

    @Test
    void shouldThrowAccessDeniedIfSearchAppointmentsWhenUserNotLoggedIn() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        final Executable action = () -> appointmentService.searchAppointments("");

        // Assert
        assertThrows(AccessDeniedException.class, action);
    }

    @Test
    void shouldThrowAccessDeniedIfUserNotLoggedInWhenGettingAppointmentById(){
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        final Executable action = () -> appointmentService.getAppointmentById(1);

        // Assert
        assertThrows(AccessDeniedException.class, action);
    }

    @Test
    void shouldReturnNullWhenAppointmentIdIsNull(){
        // Arrange
        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final Appointment appointment = appointmentService.getAppointmentById(null);

        // Assert
        assertNull(appointment);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenAppointmentIdIsZero(){
        // Arrange
        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act
        final Executable action = () -> appointmentService.getAppointmentById(0);

        // Assert
        assertThrows(NotFoundException.class, action);
    }

    @Test
    void shouldBeAbleToFetchAllAppointmentsAsAdmin() {
        // Arrange
        // Simulate logged-in as admin
        this.loggedInAsAdmin();

        // Act & Assert
        assertAll(
                this.appointments.stream()
                        .map(app -> () -> {
                            assertDoesNotThrow(() -> {
                                Appointment appointment = appointmentService.getAppointmentById(app.getId());
                                assertNotNull(appointment);
                                assertEquals(app.getId(), appointment.getId());
                            });
                        })
        );
    }


    @Test
    void shouldAllowDoctorToFetchOwnAppointments() {
        // Arrange
        Doctor doctor = this.userDoctors.getFirst().getDoctor();
        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        List<Appointment> doctorAppointments = this.appointments.stream()
                .filter(app -> app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAll(
                doctorAppointments.stream()
                        .map(app -> () -> {
                            assertDoesNotThrow(() -> {
                                Appointment appointment = appointmentService.getAppointmentById(app.getId());
                                assertNotNull(appointment);
                                assertEquals(app.getId(), appointment.getId());
                            });
                        })
        );
    }

    @Test
    void shouldDenyDoctorAccessToOthersAppointments() {
        // Arrange
        Doctor doctor = this.userDoctors.getFirst().getDoctor();
        // Simulate logged-in as doctor
        this.loggedInAsDoctor();

        List<Appointment> otherAppointments = this.appointments.stream()
                .filter(app -> !app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAll(
                otherAppointments.stream()
                        .map(app -> () -> {
                            assertThrows(AccessDeniedException.class, () -> {
                                appointmentService.getAppointmentById(app.getId());
                            });
                        })
        );
    }

    @Test
    void shouldAllowPatientToFetchOwnAppointments() {
        // Arrange
        Patient patient = this.userPatients.getFirst().getPatient();
        // Simulate logged-in as patient
        this.loggedInAsPatient();

        List<Appointment> patientAppointments = this.appointments.stream()
                .filter(app -> app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAll(
                patientAppointments.stream()
                        .map(app -> () -> {
                            assertDoesNotThrow(() -> {
                                Appointment appointment = appointmentService.getAppointmentById(app.getId());
                                assertNotNull(appointment);
                                assertEquals(app.getId(), appointment.getId());
                            });
                        })
        );
    }

    @Test
    void shouldDenyPatientAccessToOthersAppointments() {
        // Arrange
        Patient patient = this.userPatients.getFirst().getPatient();
        // Simulate logged-in as patient
        this.loggedInAsPatient();

        List<Appointment> otherAppointments = this.appointments.stream()
                .filter(app -> !app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAll(
                otherAppointments.stream()
                        .map(app -> () -> {
                            assertThrows(AccessDeniedException.class, () -> {
                                appointmentService.getAppointmentById(app.getId());
                            });
                        })
        );
    }
}