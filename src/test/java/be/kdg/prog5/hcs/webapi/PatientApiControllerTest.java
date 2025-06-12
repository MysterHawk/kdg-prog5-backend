package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.UserRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.PatchPatientDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PatientMapper;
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

import java.util.ArrayList;
import java.util.List;

import static be.kdg.prog5.hcs.TestHelper.ADMIN_USER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PatientApiControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TestHelper testHelper;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PatientMapper patientMapper;

    private List<Doctor> doctors = new ArrayList<>();
    private List<Patient> patients = new ArrayList<>();

    @BeforeEach
    void setUp() {
        this.patients = this.testHelper.createPatients();
        this.doctors = this.testHelper.createDoctors();
        this.testHelper.createUserAdmin();
    }

    @AfterEach
    void tearDown() {
        this.testHelper.cleanUp();
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldBeAbleToUpdatePatientAsAdmin() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        final PatchPatientDto patchDto = new PatchPatientDto(
                "John",
                "Doe",
                "asd@asd.be",
                "MALE",
                "2014-02-14");
        // act
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch("/api/patients/{id}", patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isNoContent());

        // assert
        final Patient updatedPatient = this.patientRepository.findById(patient.getId()).orElseThrow();
        final Patient expectedPatient = this.patientMapper.patchDtoToPatient(patchDto);
        expectedPatient.setId(patient.getId());

        assertEquals(expectedPatient, updatedPatient, "Patients was not updated correctly. Expected: " + expectedPatient + ", Actual: " + updatedPatient + ".");

    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowConflictErrorIfEmailAlreadyExistsDuringUpdate() throws Exception {
        for (final Patient patient : this.patients) {
            // arrange
            final Patient otherPatient = this.patients.stream().filter(d -> !d.getId().equals(patient.getId())).findFirst().orElseThrow();
            final PatchPatientDto patchDto = new PatchPatientDto();
            patchDto.setEmail(otherPatient.getEmail());
            // act
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch("/api/patients/{id}", patient.getId()).with(csrf())
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.testHelper.asJsonString(patchDto)))
                    .andExpect(status().isConflict());

            // assert
            final Patient updatedPatient = this.patientRepository.findById(patient.getId()).orElseThrow();
            // assert that the patient has not been updated
            assertEquals(patient, updatedPatient, "Patients was updated even though the email already existed in the database. Expected: " + patient + ", Actual: " + updatedPatient + ".");
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAnNotFoundExceptionIfPatientDoesNotExist() throws Exception {
        // arrange
        final PatchPatientDto patchDto = new PatchPatientDto();
        patchDto.setName("John");
        // act & assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch("/api/patients/{id}", 99999).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldThrowAForbiddenExceptionIfNotLoggedIn() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        final PatchPatientDto patchDto = new PatchPatientDto();
        patchDto.setName("John");
        // act & assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch("/api/patients/{id}", patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAUserErrorIfJsonIsInvalid() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        final String malformedJson = "{ \"name\": invalid_json }";
        // act & assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch("/api/patients/{id}", patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowValidationExceptionForInvalidPatientDataDuringUpdate() throws Exception {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final PatchPatientDto invalidDto = new PatchPatientDto(
                "",        // name - blank
                "",        // surname - blank
                "asd",     // invalid email
                "M",       // invalid gender (assuming only MALE, FEMALE, OTHER)
                "2"        // invalid date format
        );

        // Act & Assert
        this.mockMvc.perform(MockMvcRequestBuilders.patch("/api/patients/{id}", patient.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(this.testHelper.asJsonString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Name must not be blank"))
                .andExpect(jsonPath("$.errors.surname").value("Surname must not be blank"))
                .andExpect(jsonPath("$.errors.email").value("Email should be valid"))
                .andExpect(jsonPath("$.errors.gender").value("Gender must be MALE, FEMALE or OTHER"))
                .andExpect(jsonPath("$.errors.birthDate").value("Birth date must be in format yyyy-MM-dd"));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowExceptionForNullOrEmptyRequestBodyInUpdatePatient() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        // act & assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch("/api/patients/{id}", patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldHandlePartialUpdatesCorrectly() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        final PatchPatientDto patchDto = new PatchPatientDto();
        patchDto.setName("John");
        // act & assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch("/api/patients/{id}", patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.testHelper.asJsonString(patchDto)))
                .andExpect(status().isNoContent());

        // assert
        final Patient updatedPatient = this.patientRepository.findById(patient.getId()).orElseThrow();
        assertEquals(updatedPatient.getName(), patchDto.getName(), "Patients was not updated correctly. Expected: " + patchDto.getName() + ", Actual: " + updatedPatient.getName() + ".");
    }

    @Test
    void shouldBeAbleToUpdatePatientAsDoctor() throws Exception {
        for (final Doctor doctor : this.doctors) {
            // arrange
            final CustomUser userDoctor = this.testHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            for (final Patient patient : this.patients) {
                final PatchPatientDto patchDto = new PatchPatientDto();
                patchDto.setName("John");
                patchDto.setSurname("Smith");
                // act & assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .patch("/api/patients/{id}", patient.getId())
                                        .with(csrf()).with(user(userDoctor))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(this.testHelper.asJsonString(patchDto)))
                        .andExpect(status().isNoContent());

                // assert
                final Patient updatedPatient = this.patientRepository.findById(patient.getId()).orElseThrow();
                assertEquals(updatedPatient.getName(), patchDto.getName(), "Patients was not updated correctly. Expected: " + patchDto.getName() + ", Actual: " + updatedPatient.getName() + ".");
                assertEquals(updatedPatient.getSurname(), patchDto.getSurname(), "Patients was not updated correctly. Expected: " + patchDto.getSurname() + ", Actual: " + updatedPatient.getSurname() + ".");
            }
        }
    }

    @Test
    void shouldBeAbleToUpdatePatientAsPatientIfItself() throws Exception {
        for (final Patient patient : this.patients) {
            // arrange
            final CustomUser userPatient = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            final PatchPatientDto patchDto = new PatchPatientDto();
            patchDto.setName("John");
            patchDto.setSurname("Smith");
            // act & assert
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch("/api/patients/{id}", patient.getId())
                                    .with(csrf()).with(user(userPatient))
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.testHelper.asJsonString(patchDto)))
                    .andExpect(status().isNoContent());

            // assert
            final Patient updatedPatient = this.patientRepository.findById(patient.getId()).orElseThrow();
            assertEquals(updatedPatient.getName(), patchDto.getName(), "Patients was not updated correctly. Expected: " + patchDto.getName() + ", Actual: " + updatedPatient.getName() + ".");
            assertEquals(updatedPatient.getSurname(), patchDto.getSurname(), "Patients was not updated correctly. Expected: " + patchDto.getSurname() + ", Actual: " + updatedPatient.getSurname() + ".");
        }
    }

    @Test
    void shouldNotBeAbleToUpdatePatientAsPatientIfNotItself() throws Exception {
        for (final Patient patient : this.patients) {
            // arrange
            final CustomUser userPatient = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            final PatchPatientDto patchDto = new PatchPatientDto();
            patchDto.setName("John");
            patchDto.setSurname("Smith");

            final Patient otherPatient = this.patients.stream().filter(d -> !d.getId().equals(patient.getId())).findFirst().orElseThrow();
            // act & assert
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch("/api/patients/{id}", otherPatient.getId())
                                    .with(csrf()).with(user(userPatient))
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.testHelper.asJsonString(patchDto)))
                    .andExpect(status().isForbidden());

            // assert
            final Patient stayedTheSame = this.patientRepository.findById(otherPatient.getId()).orElseThrow();
            assertEquals(otherPatient, stayedTheSame, "Patients was updated even though the user was not the patient itself. Expected: " + otherPatient + ", Actual: " + stayedTheSame + ".");
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldIBeAbleToDeletePatientAsAdmin() throws Exception {
        for (final Patient patient : this.patients) {
            // arrange
            final CustomUser userPatient = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            // act
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .delete("/api/patients/{id}", patient.getId())
                                    .with(csrf()))
                    .andExpect(status().isNoContent());

            // assert
            // check for patient/user entity if they still exists in the database
            assertFalse(this.patientRepository.existsById(patient.getId()), "Patient was not deleted correctly.");
            assertFalse(this.userRepository.existsById(userPatient.getId()), "User was not deleted correctly.");
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAnNotFoundExceptionIfPatientDoesNotExistWhenDeleting() throws Exception {
        // act & assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete("/api/patients/{id}", 9999)
                                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldThrowAForbiddenExceptionIfNotLoggedInWhenDeleting() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete("/api/patients/{id}", patient.getId())
                                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldThrowAForbiddenExceptionAsDoctorWhenDeleting() throws Exception {
        // arrange
        for (final Doctor doctor : this.doctors) {
            for (final Patient patient : this.patients) {
                final CustomUser userDoctor = this.testHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);
                // act & assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .delete("/api/patients/{id}", patient.getId())
                                        .with(csrf()).with(user(userDoctor)))
                        .andExpect(status().isForbidden());
            }
        }
    }

    @Test
    void shouldThrowAForbiddenExceptionAsPatientWhenDeleting() throws Exception {
        // arrange
        for (final Patient patient : this.patients) {
            final CustomUser userPatient = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            for (final Patient patientToDelete : this.patients) {
                // act & assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .delete("/api/patients/{id}", patientToDelete.getId())
                                        .with(csrf()).with(user(userPatient)))
                        .andExpect(status().isForbidden());
            }
        }
    }
}