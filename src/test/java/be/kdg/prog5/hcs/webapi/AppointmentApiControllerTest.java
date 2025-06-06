package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.AppointmentMapper;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static be.kdg.prog5.hcs.TestHelper.*;
import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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
    private AppointmentMapper appointmentMapper;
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

    private void compareAppointments(final List<Appointment> expectedAppointments, final int expectedSize, final String searchTerm) throws Exception {
        // Arrange
        // Convert expected appointments to DTOs for comparison
        final List<AppointmentDto> expectedAppointmentDtos = expectedAppointments.stream()
                .map(this.appointmentMapper::toAppointmentDto)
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
        final List<AppointmentDto> actualAppointmentDtos = this.testHelper.convertJsonToAppointmentDto(jsonResponse);

        // Assert - compare DTOs directly
        assertEquals(expectedSize, actualAppointmentDtos.size());
        assertEquals(new HashSet<>(expectedAppointmentDtos), new HashSet<>(actualAppointmentDtos));
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void getAllAppointmentsForAdminShouldReturnSixAppointments() throws Exception {
        // Arrange
        final List<Appointment> expectedAppointments = this.appointmentRepository.findAll();

        // Act & Assert
        this.compareAppointments(expectedAppointments, TOTAL_APPOINTMENTS, "");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void getAllAppointmentsForDoctorShouldReturnTwoAppointments() throws Exception {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> expectedAppointments = this.appointmentRepository.findAllAppointmentsByDoctor(doctor);

        // Act & Assert
        this.compareAppointments(expectedAppointments, APPOINTMENTS_PER_DOCTOR, "");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void getAllAppointmentsForPatientShouldReturnThreeAppointments() throws Exception {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final List<Appointment> expectedAppointments = this.appointmentRepository.findAllAppointmentsByPatient(patient);

        // Act & Assert
        this.compareAppointments(expectedAppointments, APPOINTMENTS_FIRST_PATIENT, "");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForAdminShouldReturnTwoAppointments() throws Exception {
        // Arrange
        final Doctor doctor = this.doctors.get(1);
        final List<Appointment> expectedAppointments = this.appointmentRepository.findAllByDoctorName(doctor.getName());

        // Act & Assert
        this.compareAppointments(expectedAppointments, APPOINTMENTS_SECOND_PATIENT, doctor.getName());
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForDoctorShouldReturnOneAppointment() throws Exception {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        // get expected appointments
        final List<Appointment> expectedAppointments = this.appointmentRepository
                .findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        // Act & Assert
        this.compareAppointments(expectedAppointments, SINGLE_APPOINTMENT, patient.getEmail());
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForPatientShouldReturnOneAppointment() throws Exception {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.get(1);

        // get expected appointments
        final List<Appointment> expectedAppointments = this.appointmentRepository
                .findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Act & Assert
        this.compareAppointments(expectedAppointments, SINGLE_APPOINTMENT, doctor.getName());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForAdminShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String nonExistentSearchTerm = "nonexistent_doctor";

        // Act & Assert
        this.mockMvc.perform(
                get("/api/appointments?searchTerm={searchTerm}", nonExistentSearchTerm)
        ).andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForDoctorShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String nonExistentPatientEmail = "nonexistent.patient@example.com";

        // Act & Assert
        this.mockMvc.perform(
                get("/api/appointments?searchTerm={searchTerm}", nonExistentPatientEmail)
        ).andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForPatientShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String nonExistentDoctorName = "Dr. Nonexistent";

        // Act & Assert
        this.mockMvc.perform(
                get("/api/appointments?searchTerm={searchTerm}", nonExistentDoctorName)
        ).andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void deleteAppointmentAsAdminShouldSucceed() throws Exception {
        // Arrange
        final Appointment appointmentToDelete = this.appointments.getFirst();
        final Integer appointmentId = appointmentToDelete.getId();

        // Verify appointment exists before deletion
        assertTrue(this.appointmentRepository.existsById(appointmentId));

        // Act & Assert
        this.mockMvc.perform(delete("/api/appointments/{id}", appointmentId).with(csrf()))
                .andExpect(status().isNoContent());

        // Verify appointment is deleted
        assertFalse(this.appointmentRepository.existsById(appointmentId));
    }

    @Test
    void deleteAppointmentAsAnyDoctorForOwnAppointmentShouldSucceed() throws Exception {
        // Arrange
        for (final Doctor doctor : this.doctors) {
            // skip the last doctor, it has no appointments
            if (doctor == this.doctors.getLast()) continue;

            // get logged-in user doctor
            final CustomUser userDoctor = this.testHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Find an appointment that belongs to this doctor
            final Appointment appointmentToDelete = this.appointments.stream()
                    .filter(appointment -> appointment.getDoctor().getId().equals(doctor.getId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No appointment found for doctor"));

            final Integer appointmentId = appointmentToDelete.getId();

            // Verify appointment exists before deletion
            assertTrue(this.appointmentRepository.existsById(appointmentId));

            // Act & Assert
            this.mockMvc.perform(delete("/api/appointments/{id}", appointmentId)
                            .with(csrf())
                            .with(user(userDoctor)))
                    .andExpect(status().isNoContent());

            // Verify appointment is deleted
            assertFalse(this.appointmentRepository.existsById(appointmentId));
        }
    }

    @Test
    void deleteAppointmentAsAnyDoctorForOtherDoctorAppointmentShouldReturnForbidden() throws Exception {
        // Arrange
        for (final Doctor doctor : this.doctors) {
            // skip the last doctor, it has no appointments
            if (doctor == this.doctors.getLast()) continue;

            // get logged-in user doctor
            final CustomUser userDoctor = this.testHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Find an appointment that belongs to a different doctor
            final Appointment appointmentOfOtherDoctor = this.appointments.stream()
                    .filter(appointment -> !appointment.getDoctor().getId().equals(doctor.getId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No appointment found for other doctor"));

            final Integer appointmentId = appointmentOfOtherDoctor.getId();

            // Verify appointment exists before attempted deletion
            assertTrue(this.appointmentRepository.existsById(appointmentId));

            // Act & Assert
            this.mockMvc.perform(delete("/api/appointments/{id}", appointmentId)
                            .with(csrf())
                            .with(user(userDoctor))
                    ).andExpect(status().isForbidden());

            // Verify appointment still exists (was not deleted)
            assertTrue(this.appointmentRepository.existsById(appointmentId));
        }
    }

    @Test
    void deleteAppointmentAsAnyPatientShouldReturnForbidden() throws Exception {
        // Arrange
        for(final Patient patient : this.patients){
            // get logged-in user patient
            final CustomUser userPatient = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            for(final Appointment appointment : this.appointments){
                // Verify appointment exists before attempted deletion
                assertTrue(this.appointmentRepository.existsById(appointment.getId()));

                // Act & Assert
                this.mockMvc.perform(delete("/api/appointments/{id}", appointment.getId())
                                .with(csrf())
                                .with(user(userPatient))
                        ).andExpect(status().isForbidden());

                // Verify appointment still exists (was not deleted)
                assertTrue(this.appointmentRepository.existsById(appointment.getId()));
            }
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void deleteNonExistentAppointmentAsAdminShouldReturnNotFound() throws Exception {
        // Arrange
        final Integer nonExistentId = 99999;

        // Verify appointment does not exist
        assertFalse(this.appointmentRepository.existsById(nonExistentId));

        // Act & Assert
        this.mockMvc.perform(delete("/api/appointments/{id}", nonExistentId).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void deleteNonExistentAppointmentAsDoctorShouldReturnNotFound() throws Exception {
        // Arrange
        final Integer nonExistentId = 99999;

        // Verify appointment does not exist
        assertFalse(this.appointmentRepository.existsById(nonExistentId));

        // Act & Assert
        this.mockMvc.perform(delete("/api/appointments/{id}", nonExistentId).with(csrf()))
                .andExpect(status().isNotFound());
    }
}