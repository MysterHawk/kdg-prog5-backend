package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchDoctorDto;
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDateTime;
import java.util.*;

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

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentAsAdminShouldReturnNoContent() throws Exception {
        // Arrange
        final Appointment appointmentToUpdate = this.appointments.getFirst();
        final Doctor newDoctor = this.doctors.get(1); // Different doctor
        final String newLocation = "Updated Room 301";

        final PatchAppointmentDto patchDto = this.testHelper.createPatchAppointmentDto(
                newDoctor.getId(),
                appointmentToUpdate.getPatient().getId(),
                appointmentToUpdate.getDateAppointment(),
                newLocation
        );

        // Act & Assert
        this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isNoContent());

        // Verify the appointment was actually updated
        final Appointment updatedAppointment = this.appointmentRepository.findById(appointmentToUpdate.getId()).orElseThrow();
        assertEquals(newDoctor.getId(), updatedAppointment.getDoctor().getId());
        assertEquals(newLocation, updatedAppointment.getLocation());
    }

    @Test
    void updateOwnAppointmentAsAnyDoctorShouldReturnNoContent() throws Exception {
        // Arrange
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.testHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Skip the 4th doctor who has no appointments by design
            if (doctor.equals(this.doctors.getLast())) continue;

            // Find an appointment belonging to this doctor
            final Appointment appointmentToUpdate = this.appointments.stream()
                    .filter(a -> a.getDoctor().getId().equals(doctor.getId()))
                    .findFirst()
                    .orElseThrow();

            final String newLocation = "Updated Room 401";
            final PatchAppointmentDto patchDto = this.testHelper.createPatchAppointmentDto(
                    null,
                    this.patients.getLast().getId(),
                    null,
                    newLocation
            );

            // Act & Assert
            this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId())
                            .with(csrf()).with(user(userDoctor))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(this.testHelper.asJsonString(patchDto)))
                    .andExpect(status().isNoContent());

            // Verify the appointment was updated
            final Appointment updatedAppointment = this.appointmentRepository.findById(appointmentToUpdate.getId()).orElseThrow();
            assertEquals(newLocation, updatedAppointment.getLocation());
        }
    }

    @Test
    void updateOtherDoctorAppointmentAsAnyDoctorShouldReturnForbidden() throws Exception {
        // Arrange
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.testHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Skip the 4th doctor who has no appointments by design
            if (doctor.equals(this.doctors.getLast())) continue;

            // Find an appointment NOT belonging to this doctor
            final Appointment appointmentToUpdate = this.appointments.stream()
                    .filter(a -> !a.getDoctor().getId().equals(doctor.getId()))
                    .findFirst()
                    .orElseThrow();

            final PatchAppointmentDto patchDto = this.testHelper.createPatchAppointmentDto(
                    null,
                    this.patients.getFirst().getId(),
                    null,
                    "Should not update"
            );

            // Act & Assert
            this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId())
                            .with(csrf()).with(user(userDoctor))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(this.testHelper.asJsonString(patchDto)))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void updateAnyAppointmentAsAnyPatientShouldReturnForbidden() throws Exception {
        // Arrange
        for (final Patient patient : this.patients) {
            final CustomUser userPatient = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);

            for (final Appointment appointmentToUpdate : this.appointments) {

                final PatchAppointmentDto patchDto = this.testHelper.createPatchAppointmentDto(
                        appointmentToUpdate.getDoctor().getId(),
                        appointmentToUpdate.getPatient().getId(),
                        appointmentToUpdate.getDateAppointment(),
                        "Patient attempt"
                );

                // Act & Assert
                this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId())
                                .with(csrf()).with(user(userPatient))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.testHelper.asJsonString(patchDto)))
                        .andExpect(status().isForbidden());
            }
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateNonExistentAppointmentShouldReturnNotFound() throws Exception {
        // Arrange
        final Integer nonExistentId = 999999;
        final PatchAppointmentDto patchDto = this.testHelper.createPatchAppointmentDto(
                this.doctors.getFirst().getId(),
                this.patients.getFirst().getId(),
                LocalDateTime.now(),
                "Non-existent appointment"
        );

        // Act & Assert
        this.mockMvc.perform(patch("/api/appointments/{id}", nonExistentId).with(csrf()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentWithEmptyDataShouldReturnNoContentAndNotUpdate() throws Exception {
        // Arrange
        final Appointment appointmentToUpdate = this.appointments.getFirst();
        final PatchAppointmentDto emptyPatchDto = new PatchAppointmentDto();

        // Act & Assert
        this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(emptyPatchDto)))
                .andExpect(status().isNoContent());

        // Verify the appointment was updated
        final Appointment updatedAppointment = this.appointmentRepository.findById(appointmentToUpdate.getId()).orElseThrow();
        assertEquals(appointmentToUpdate, updatedAppointment);
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentDateTimeShouldUpdateSuccessfully() throws Exception {
        // Arrange
        final Appointment appointmentToUpdate = this.appointments.getFirst();
        final LocalDateTime newDateTime = LocalDateTime.now().plusDays(1).withHour(14).withMinute(30).withNano(0);

        final PatchAppointmentDto patchDto = this.testHelper.createPatchAppointmentDto(
                appointmentToUpdate.getDoctor().getId(),
                appointmentToUpdate.getPatient().getId(),
                newDateTime,
                appointmentToUpdate.getLocation()
        );

        // Act & Assert
        this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isNoContent());

        // Verify the datetime was updated
        final Appointment updatedAppointment = this.appointmentRepository.findById(appointmentToUpdate.getId()).orElseThrow();
        assertEquals(newDateTime, updatedAppointment.getDateAppointment());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentPatientShouldUpdateSuccessfully() throws Exception {
        // Arrange
        final Appointment appointmentToUpdate = this.appointments.getFirst();
        final Patient newPatient = this.patients.stream()
                .filter(p -> !p.getId().equals(appointmentToUpdate.getPatient().getId()))
                .findFirst()
                .orElseThrow();

        final PatchAppointmentDto patchDto = this.testHelper.createPatchAppointmentDto(
                appointmentToUpdate.getDoctor().getId(),
                newPatient.getId(),
                appointmentToUpdate.getDateAppointment(),
                appointmentToUpdate.getLocation()
        );

        // Act & Assert
        this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isNoContent());

        // Verify the patient was updated
        final Appointment updatedAppointment = this.appointmentRepository.findById(appointmentToUpdate.getId()).orElseThrow();
        assertEquals(newPatient.getId(), updatedAppointment.getPatient().getId());
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentWithPartialDataShouldUpdateOnlyProvidedFields() throws Exception {
        // Arrange
        final Appointment appointmentToUpdate = this.appointments.getFirst();
        final String originalLocation = appointmentToUpdate.getLocation();
        final LocalDateTime originalDateTime = appointmentToUpdate.getDateAppointment();
        final String newLocation = "Partially Updated Room";

        // Create a patch DTO with only location update (assuming other fields can be null for partial updates)
        final PatchAppointmentDto patchDto = new PatchAppointmentDto();
        // Set only the location field
        patchDto.setLocation(newLocation);

        // Act & Assert
        this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isNoContent());

        // Verify only the intended field was updated
        final Appointment updatedAppointment = this.appointmentRepository.findById(appointmentToUpdate.getId()).orElseThrow();
        // The location should be updated while other fields remain the same
        assertEquals(originalDateTime, updatedAppointment.getDateAppointment());
        assertNotEquals(originalLocation, updatedAppointment.getLocation());
    }

    @Test
    void updateAppointmentWithoutAuthenticationShouldReturnForbidden() throws Exception {
        // Arrange
        final Appointment appointmentToUpdate = this.appointments.getFirst();
        final PatchAppointmentDto patchDto = this.testHelper.createPatchAppointmentDto(
                appointmentToUpdate.getDoctor().getId(),
                appointmentToUpdate.getPatient().getId(),
                appointmentToUpdate.getDateAppointment(),
                "Unauthorized attempt"
        );

        // Act & Assert - No authentication context
        this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentWithMalformedJsonShouldReturnBadRequest() throws Exception {
        // Arrange
        final Appointment appointmentToUpdate = this.appointments.getFirst();
        final String malformedJson = "{ \"doctorId\": invalid_json }";

        // Act & Assert
        this.mockMvc.perform(patch("/api/appointments/{id}", appointmentToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowValidationExceptionForInvalidAppointmentDataDuringUpdate() throws Exception {
        // Arrange
        final Appointment appointment = this.appointments.getFirst();

        final PatchAppointmentDto invalidDto = new PatchAppointmentDto(
                -1,                  // doctorId, if present, must be greater than 0, not negative
                -1,                          // patientId, if present, must be greater than 0, not negative
                Collections.singletonList(-1),  // prescription Ids, if present, must be greater than 0, not negative
                "2",                         // datetime if present, must be in format yyyy-MM-dd'T'HH:mm:ss
                ""                           // location if present, must not be blank
        );

        // Act & Assert
        this.mockMvc.perform(MockMvcRequestBuilders.patch("/api/appointments/{id}", appointment.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.dateAppointment").value("Birth date must be in format yyyy-MM-dd HH:mm:ss"))
                .andExpect(jsonPath("$.errors.doctorId").value("doctorId must be greater than 0"))
                .andExpect(jsonPath("$.errors.patientId").value("patientId must be greater than 0"))
                .andExpect(jsonPath("$.errors.location").value("Gender must not be blank"))
                .andExpect(jsonPath("$.errors['prescriptionsIds[0]']").value("Prescription ID must be greater than 0"));

    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowExceptionForNullOrEmptyRequestBodyInUpdateAppointment() throws Exception {
        // arrange
        final Appointment appointment = this.appointments.getFirst();
        // act & assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch("/api/appointments/{id}", appointment.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowConflictErrorIfAppointmentAlreadyExistsDuringUpdate() throws Exception {
        // arrange
        for(final Patient patient : this.patients){
            // skip the last patient, it has only one appointment
            if (patient == this.patients.getLast()) continue;
            // get all appointments for the current patient
            final List<Appointment> userAppointments = this.appointments
                    .stream()
                    .filter(appointment -> appointment.getPatient().getId().equals(patient.getId())).toList();

            // get the first appointment to update and the second appointment to have a conflict with
            final Appointment appointmentToUpdate = userAppointments.getFirst();
            final Appointment appointmentToHaveAConflictWith = userAppointments.getLast();


            final PatchAppointmentDto patchDto = new PatchAppointmentDto(
                    appointmentToHaveAConflictWith.getDoctor().getId(),
                    appointmentToHaveAConflictWith.getPatient().getId(),
                    null, // prescriptions are not considered in this test
                    TestHelper.formatDateTime(appointmentToHaveAConflictWith.getDateAppointment()),
                    appointmentToHaveAConflictWith.getLocation()
            );

            // act
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch("/api/appointments/{id}", appointmentToUpdate.getId()).with(csrf())
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.testHelper.asJsonString(patchDto)))
                    .andExpect(status().isConflict());

            // assert
            final Appointment updatedAppointment = this.appointmentRepository.findById(appointmentToUpdate.getId()).orElseThrow();
            // assert that the appointment has not been updated
            assertEquals(appointmentToUpdate, updatedAppointment);
        }
    }
}