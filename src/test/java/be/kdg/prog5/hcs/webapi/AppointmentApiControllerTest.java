package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.AppointmentMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.User;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.UserRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.security.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.net.http.HttpHeaders;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AppointmentApiControllerTest {
    @Autowired
    private MockMvc mockMvc;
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
    @Autowired
    private AppointmentMapper appointmentMapper;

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

    private List<AppointmentDto> convertJsonToDto(String jsonResponse) throws JsonProcessingException {
        // Convert JSON to List of AppointmentDto objects
        final ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return objectMapper.readValue(
                jsonResponse,
                new TypeReference<>() {
                }
        );
    }

    private void compareAppointments(List<Appointment> expectedAppointments, int expectedSize, String searchTerm) throws Exception {
        // Arrange
        // Convert expected appointments to DTOs for comparison
        final List<AppointmentDto> expectedAppointmentDtos = expectedAppointments.stream()
                .map(appointmentMapper::toAppointmentDto)
                .toList();

        // Act & Assert
        final var mvcResult = this.mockMvc.perform(
                        get("/api/appointments?searchTerm={searchTerm}", searchTerm)
                ).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(expectedAppointments.size()))
                .andReturn();

        // Extract the JSON response as string
        final String jsonResponse = mvcResult.getResponse().getContentAsString();
        // Convert JSON to List of AppointmentDto objects
        final List<AppointmentDto> actualAppointmentDtos = convertJsonToDto(jsonResponse);

        // Assert - compare DTOs directly
        assertEquals(expectedSize, actualAppointmentDtos.size());
        assertEquals(new HashSet<>(expectedAppointmentDtos), new HashSet<>(actualAppointmentDtos));
    }

    @Test
    @Transactional
    void getAllAppointmentsForAdminShouldReturnSixAppointments() throws Exception {
        // Arrange
        final List<Appointment> expectedAppointments = this.appointmentRepository.findAll();

        // Simulate that the user is logged in as admin
        loggedInAsAdmin();

        // Act & Assert
        compareAppointments(expectedAppointments, 6, "");
    }

    @Test
    @Transactional
    void getAllAppointmentsForDoctorShouldReturnTwoAppointments() throws Exception {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final List<Appointment> expectedAppointments = this.appointmentRepository.findAllAppointmentsByDoctor(doctor);

        // Simulate that the user is logged in as admin
        loggedInAsDoctor();

        // Act & Assert
        compareAppointments(expectedAppointments, 2, "");
    }

    @Test
    @Transactional
    void getAllAppointmentsForPatientShouldReturnThreeAppointments() throws Exception {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final List<Appointment> expectedAppointments = this.appointmentRepository.findAllAppointmentsByPatient(patient);

        // Simulate that the user is logged in as admin
        loggedInAsPatient();

        // Act & Assert
        compareAppointments(expectedAppointments, 3, "");
    }

    @Test
    @Transactional
    void searchAppointmentsForAdminShouldReturnTwoAppointments() throws Exception {
        // Arrange
        final Doctor doctor = this.userDoctors.get(1).getDoctor();
        final List<Appointment> expectedAppointments = this.appointmentRepository.findAllByDoctorName(doctor.getName());

        // Simulate that the user is logged in as admin
        loggedInAsAdmin();

        // Act & Assert
        compareAppointments(expectedAppointments, 2, doctor.getName());
    }

    @Test
    @Transactional
    void searchAppointmentsForDoctorShouldReturnOneAppointment() throws Exception {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();
        final Patient patient = this.userPatients.getFirst().getPatient();

        // get expected appointments
        final List<Appointment> expectedAppointments = this.appointmentRepository
                .findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        // Simulate that the user is logged in as admin
        loggedInAsDoctor();

        // Act & Assert
        compareAppointments(expectedAppointments, 1, patient.getEmail());
    }

    @Test
    @Transactional
    void searchAppointmentsForPatientShouldReturnOneAppointment() throws Exception {
        // Arrange
        final Patient patient = this.userPatients.getFirst().getPatient();
        final Doctor doctor = this.userDoctors.get(1).getDoctor();

        // get expected appointments
        final List<Appointment> expectedAppointments = this.appointmentRepository
                .findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Simulate that the user is logged in as admin
        loggedInAsPatient();

        // Act & Assert
        compareAppointments(expectedAppointments, 1, doctor.getName());
    }

    @Test
    @Transactional
    void searchAppointmentsForAdminShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String nonExistentSearchTerm = "nonexistent_doctor";

        // Simulate that the user is logged in as admin
        loggedInAsAdmin();

        // Act & Assert
        this.mockMvc.perform(
                get("/api/appointments?searchTerm={searchTerm}", nonExistentSearchTerm)
        ).andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    void searchAppointmentsForDoctorShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String nonExistentPatientEmail = "nonexistent.patient@example.com";

        // Simulate that the user is logged in as doctor
        loggedInAsDoctor();

        // Act & Assert
        this.mockMvc.perform(
                get("/api/appointments?searchTerm={searchTerm}", nonExistentPatientEmail)
        ).andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    void searchAppointmentsForPatientShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String nonExistentDoctorName = "Dr. Nonexistent";

        // Simulate that the user is logged in as patient
        loggedInAsPatient();

        // Act & Assert
        this.mockMvc.perform(
                get("/api/appointments?searchTerm={searchTerm}", nonExistentDoctorName)
        ).andExpect(status().isNoContent());
    }

    @Test
    void deleteAppointmentAsAdminShouldSucceed() throws Exception {
        // Arrange
        final Appointment appointmentToDelete = this.appointments.getFirst();
        final Integer appointmentId = appointmentToDelete.getId();

        // Simulate that the user is logged in as admin
        loggedInAsAdmin();

        // Verify appointment exists before deletion
        assertTrue(appointmentRepository.existsById(appointmentId));

        // Act & Assert
        mockMvc.perform(delete("/api/appointments/{id}", appointmentId).with(csrf()))
                .andExpect(status().isNoContent());

        // Verify appointment is deleted
        assertFalse(appointmentRepository.existsById(appointmentId));
    }

    @Test
    void deleteAppointmentAsDoctorForOwnAppointmentShouldSucceed() throws Exception {
        // Arrange
        final Doctor doctor = this.userDoctors.getFirst().getDoctor();

        // Simulate that the user is logged in as doctor
        loggedInAsDoctor();

        // Find an appointment that belongs to this doctor
        final Appointment appointmentToDelete = this.appointments.stream()
                .filter(appointment -> appointment.getDoctor().getId().equals(doctor.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No appointment found for doctor"));

        final Integer appointmentId = appointmentToDelete.getId();

        // Verify appointment exists before deletion
        assertTrue(appointmentRepository.existsById(appointmentId));

        // Act & Assert
        mockMvc.perform(delete("/api/appointments/{id}", appointmentId).with(csrf()))
                .andExpect(status().isNoContent());

        // Verify appointment is deleted
        assertFalse(appointmentRepository.existsById(appointmentId));
    }

    @Test
    void deleteAppointmentAsDoctorForOtherDoctorAppointmentShouldReturnForbidden() throws Exception {
        // Arrange
        final Doctor currentDoctor = this.userDoctors.getFirst().getDoctor();

        // Simulate that the user is logged in as doctor
        loggedInAsDoctor();

        // Find an appointment that belongs to a different doctor
        final Appointment appointmentOfOtherDoctor = this.appointments.stream()
                .filter(appointment -> !appointment.getDoctor().getId().equals(currentDoctor.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No appointment found for other doctor"));

        final Integer appointmentId = appointmentOfOtherDoctor.getId();

        // Verify appointment exists before attempted deletion
        assertTrue(appointmentRepository.existsById(appointmentId));

        // Act & Assert
        mockMvc.perform(delete("/api/appointments/{id}", appointmentId).with(csrf()))
                .andExpect(status().isForbidden());

        // Verify appointment still exists (was not deleted)
        assertTrue(appointmentRepository.existsById(appointmentId));
    }

    @Test
    void deleteAppointmentAsPatientShouldReturnForbidden() throws Exception {
        // Arrange
        final Appointment appointmentToDelete = this.appointments.getFirst();
        final Integer appointmentId = appointmentToDelete.getId();

        // Simulate that the user is logged in as patient
        loggedInAsPatient();

        // Verify appointment exists before attempted deletion
        assertTrue(appointmentRepository.existsById(appointmentId));

        // Act & Assert
        mockMvc.perform(delete("/api/appointments/{id}", appointmentId).with(csrf()))
                .andExpect(status().isForbidden());

        // Verify appointment still exists (was not deleted)
        assertTrue(appointmentRepository.existsById(appointmentId));
    }

    @Test
    void deleteNonExistentAppointmentAsAdminShouldReturnNotFound() throws Exception {
        // Arrange
        final Integer nonExistentId = 99999;

        // Simulate that the user is logged in as admin
        loggedInAsAdmin();

        // Verify appointment does not exist
        assertFalse(appointmentRepository.existsById(nonExistentId));

        // Act & Assert
        mockMvc.perform(delete("/api/appointments/{id}", nonExistentId).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteNonExistentAppointmentAsDoctorShouldReturnNotFound() throws Exception {
        // Arrange
        final Integer nonExistentId = 99999;

        // Simulate that the user is logged in as doctor
        loggedInAsDoctor();

        // Verify appointment does not exist
        assertFalse(appointmentRepository.existsById(nonExistentId));

        // Act & Assert
        mockMvc.perform(delete("/api/appointments/{id}", nonExistentId).with(csrf()))
                .andExpect(status().isNotFound());
    }
}