package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.constants.ApiEndpoints;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.helpers.DtoHelper;
import be.kdg.prog5.hcs.helpers.SecurityHelper;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.repository.UserRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.PatchDoctorDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.DoctorMapper;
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

import static be.kdg.prog5.hcs.constants.TestUsers.ADMIN_USER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


/**
 * Unit tests for the Appointment API Controller.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@SuppressWarnings({"PMD.TooManyMethods", "PMD.TooManyStaticImports", "PMD.ExcessiveImports", "PMD.AvoidInstantiatingObjectsInLoops"})
class DoctorApiControllerTest {
    /**
     * MockMvc instance for testing the API endpoints
     */
    @Autowired
    private MockMvc mockMvc;
    /**
     * Helper class for test setup and utilities
     */
    @Autowired
    private TestHelper testHelper;
    /**
     * Helper class for converting JSON to DTOs and vice versa
     */
    @Autowired
    private DtoHelper dtoHelper;

    /**
     * Helper class for managing security-related operations
     */
    @Autowired
    private SecurityHelper securityHelper;

    /**
     * Repository for managing doctor data persistence
     */
    @Autowired
    private DoctorRepository docRepo;
    /**
     * Repository for managing user authentication data
     */
    @Autowired
    private UserRepository userRepo;
    /**
     * Mapper for converting between Doctor entities and DTOs
     */
    @Autowired
    private DoctorMapper docMapper;

    /**
     * List of doctors and patients created for testing
     */
    private List<Doctor> doctors;
    /**
     * List of patients created for testing
     */
    private List<Patient> patients;

    /**
     * Constructor for DoctorApiControllerTest.
     */
    public DoctorApiControllerTest() {
        doctors = new ArrayList<>();
        patients = new ArrayList<>();
    }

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
    void shouldBeAbleToUpdateDoctorAsAdmin() throws Exception {
        // arrange
        final Doctor doctor = this.doctors.getFirst();
        final PatchDoctorDto patchDto = new PatchDoctorDto(
                "John",
                "Doe",
                "asd@asd.be",
                "MALE",
                "2014-02-14");
        // act
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            // assert that the doctor was updated
                            final Doctor updatedDoctor = this.docRepo.findById(doctor.getId()).orElseThrow();
                            final Doctor expectedDoctor = this.docMapper.patchDtoToDoctor(patchDto);
                            expectedDoctor.setId(doctor.getId());

                            assertEquals(expectedDoctor, updatedDoctor, "Doctor was not updated correctly. Expected: " + expectedDoctor + ", Actual: " + updatedDoctor);
                        }
                );
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowConflictErrorIfEmailAlreadyExistsDuringUpdateDoctor() throws Exception {
        for (final Doctor doctor : this.doctors) {
            // arrange
            final Doctor otherDoctor = this.doctors.stream().filter(d -> !d.getId().equals(doctor.getId())).findFirst().orElseThrow();
            final PatchDoctorDto patchDto = new PatchDoctorDto();
            patchDto.setEmail(otherDoctor.getEmail());
            // act
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId()).with(csrf())
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpectAll(
                            status().isConflict(),
                            result -> {
                                // assert
                                final Doctor updatedDoctor = this.docRepo.findById(doctor.getId()).orElseThrow();
                                // assert that the doctor has not been updated
                                assertEquals(doctor, updatedDoctor, "Doctor was updated despite email conflict.");
                            }
                    );
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAnNotFoundExceptionIfDoctorDoesNotExist() throws Exception {
        // arrange
        final PatchDoctorDto patchDto = new PatchDoctorDto();
        patchDto.setName("Mary");
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_DOCTOR_BY_ID, 99_999).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldThrowAForbiddenExceptionIfNotLoggedIn() throws Exception {
        // arrange
        final Doctor doctor = this.doctors.getFirst();
        final PatchDoctorDto patchDto = new PatchDoctorDto();
        patchDto.setName("Emily");
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAUserErrorIfJsonIsInvalid() throws Exception {
        // arrange
        final Doctor doctor = this.doctors.getFirst();
        final String malformedJson = "{ \"name\": invalid_json }";
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowValidationExceptionForInvalidDoctorDataDuringUpdate() throws Exception {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final PatchDoctorDto invalidDto = new PatchDoctorDto(
                "",        // name - blank
                "",        // surname - blank
                "asd",     // invalid email
                "M",       // invalid gender (assuming only MALE, FEMALE, OTHER)
                "2"        // invalid date format
        );

        // Act & Assert
        this.mockMvc.perform(MockMvcRequestBuilders.patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(this.dtoHelper.asJsonString(invalidDto)))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$.errors.name").value("Name must not be blank"),
                        jsonPath("$.errors.surname").value("Surname must not be blank"),
                        jsonPath("$.errors.email").value("Email should be valid"),
                        jsonPath("$.errors.gender").value("Gender must be MALE, FEMALE or OTHER"),
                        jsonPath("$.errors.birthDate").value("Birth date must be in format yyyy-MM-dd")
                );
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowExceptionForNullOrEmptyRequestBodyInUpdateDoctor() throws Exception {
        // arrange
        final Doctor doctor = this.doctors.getFirst();
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldHandlePartialUpdatesCorrectly() throws Exception {
        // arrange
        final Doctor doctor = this.doctors.getFirst();
        final PatchDoctorDto patchDto = new PatchDoctorDto();
        patchDto.setName("William");
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            // assert that only the name was updated
                            final Doctor updatedDoctor = this.docRepo.findById(doctor.getId()).orElseThrow();
                            assertEquals(updatedDoctor.getName(), patchDto.getName(), "Name was not updated correctly.");
                        }
                );
    }

    @Test
    void shouldBeAbleToUpdateDoctorAsDoctorIfItself() throws Exception {
        for (final Doctor doctor : this.doctors) {
            // arrange
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);
            final PatchDoctorDto patchDto = new PatchDoctorDto();
            patchDto.setName("Jonny");
            patchDto.setSurname("Smith");
            // act and assert
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId())
                                    .with(csrf()).with(user(userDoctor))
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpectAll(
                            status().isNoContent(),
                            result -> {
                                final Doctor updatedDoctor = this.docRepo.findById(doctor.getId()).orElseThrow();
                                assertEquals(patchDto.getName(), updatedDoctor.getName(), "Name was not updated correctly.");
                                assertEquals(patchDto.getSurname(), updatedDoctor.getSurname(), "Surname was not updated correctly.");
                            }
                    );
        }
    }

    @Test
    void shouldNotBeAbleToUpdateDoctorAsDoctorIfNotItself() throws Exception {
        for (final Doctor doctor : this.doctors) {
            // arrange
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);
            final PatchDoctorDto patchDto = new PatchDoctorDto();
            patchDto.setName("Mike");
            patchDto.setSurname("Smith");

            final Doctor otherDoctor = this.doctors.stream().filter(d -> !d.getId().equals(doctor.getId())).findFirst().orElseThrow();
            // act and assert
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch(ApiEndpoints.API_DOCTOR_BY_ID, otherDoctor.getId())
                                    .with(csrf()).with(user(userDoctor))
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpectAll(
                            status().isForbidden(),
                            result -> {
                                // assert that the other doctor was not updated
                                final Doctor stayedTheSame = this.docRepo.findById(otherDoctor.getId()).orElseThrow();
                                assertEquals(otherDoctor, stayedTheSame, "Doctor was updated despite not being the logged in user.");
                            }
                    );
        }
    }

    @Test
    void shouldThrowForbiddenExceptionIfPatientUpdatesDoctor() throws Exception {
        // arrange
        for (final Patient patient : this.patients) {
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            // act and assert
            for (final Doctor doctor : this.doctors) {
                final PatchDoctorDto patchDto = new PatchDoctorDto();
                patchDto.setName("Duke");
                patchDto.setSurname("Smith");

                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .patch(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId())
                                        .with(csrf()).with(user(userPatient))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(this.dtoHelper.asJsonString(patchDto)))
                        .andExpect(status().isForbidden());
            }
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldIBeAbleToDeleteDoctorAsAdmin() throws Exception {
        for (final Doctor doctor : this.doctors) {
            // arrange
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);
            // act
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .delete(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId())
                                    .with(csrf()))
                    .andExpectAll(
                            status().isNoContent(),
                            result -> {
                                // check for doctor/user entity if they still exist in the database
                                assertFalse(this.docRepo.existsById(doctor.getId()), "Doctor was not deleted correctly.");
                                assertFalse(this.userRepo.existsById(userDoctor.getId()), "User was not deleted correctly.");
                            }
                    );
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAnNotFoundExceptionIfDoctorDoesNotExistWhenDeleting() throws Exception {
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete(ApiEndpoints.API_DOCTOR_BY_ID, 9999)
                                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldThrowAForbiddenExceptionIfNotLoggedInWhenDeleting() throws Exception {
        // arrange
        final Doctor doctor = this.doctors.getFirst();
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId())
                                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldThrowAForbiddenExceptionAsDoctorWhenDeleting() throws Exception {
        // arrange
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);
            // act and assert
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .delete(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId())
                                    .with(csrf()).with(user(userDoctor)))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void shouldThrowAForbiddenExceptionAsPatientWhenDeleting() throws Exception {
        // arrange
        for (final Patient patient : this.patients) {
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            for (final Doctor doctor : this.doctors) {
                // act and assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .delete(ApiEndpoints.API_DOCTOR_BY_ID, doctor.getId())
                                        .with(csrf()).with(user(userPatient)))
                        .andExpect(status().isForbidden());
            }
        }
    }
}