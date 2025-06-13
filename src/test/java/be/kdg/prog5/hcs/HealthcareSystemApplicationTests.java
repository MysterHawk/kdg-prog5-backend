package be.kdg.prog5.hcs;

import be.kdg.prog5.hcs.controller.AppointmentController;
import be.kdg.prog5.hcs.controller.DoctorController;
import be.kdg.prog5.hcs.controller.PatientController;
import be.kdg.prog5.hcs.repository.*;
import be.kdg.prog5.hcs.security.UserService;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.service.DoctorService;
import be.kdg.prog5.hcs.service.PatientService;
import be.kdg.prog5.hcs.service.PrescriptionService;
import be.kdg.prog5.hcs.webapi.AppointmentApiController;
import be.kdg.prog5.hcs.webapi.DoctorApiController;
import be.kdg.prog5.hcs.webapi.PatientApiController;
import be.kdg.prog5.hcs.webapi.PrescriptionApiController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the Healthcare System application.
 */
@SpringBootTest
@ActiveProfiles("test")
@SuppressWarnings({"PMD.TooManyMethods", "PMD.TooManyFields"})
class HealthcareSystemApplicationTests {
    // Test utilities
    /**
     * Helper class for test setup and utilities
     */
    @Autowired
    private TestHelper testHelper;

    // Repository layer components
    /**
     * Repository for managing appointment data persistence
     */
    @Autowired
    private AppointmentRepository appointmentRepo;

    /**
     * Repository for managing doctor data persistence
     */
    @Autowired
    private DoctorRepository doctorRepo;

    /**
     * Repository for managing patient data persistence
     */
    @Autowired
    private PatientRepository patientRepo;

    /**
     * Repository for managing prescription data persistence
     */
    @Autowired
    private PrescriptionRepository prescriptionRepo;

    /**
     * Repository for managing user authentication data
     */
    @Autowired
    private UserRepository userRepo;

    // Service layer components
    /**
     * Service for appointment business logic
     */
    @Autowired
    private AppointmentService appointmentSvc;

    /**
     * Service for doctor business logic
     */
    @Autowired
    private DoctorService doctorSvc;

    /**
     * Service for patient business logic
     */
    @Autowired
    private PatientService patientSvc;

    /**
     * Service for prescription business logic
     */
    @Autowired
    private PrescriptionService prescriptionSvc;

    /**
     * Service for user authentication and security
     */
    @Autowired
    private UserService userSvc;

    // Web controller components
    /**
     * MVC controller for appointment web pages
     */
    @Autowired
    private AppointmentController appointmentCtrl;

    /**
     * MVC controller for doctor web pages
     */
    @Autowired
    private DoctorController doctorCtrl;

    /**
     * MVC controller for patient web pages
     */
    @Autowired
    private PatientController patientCtrl;

    // REST API controller components
    /**
     * REST API controller for appointment endpoints
     */
    @Autowired
    private AppointmentApiController appointmentApi;

    /**
     * REST API controller for doctor endpoints
     */
    @Autowired
    private DoctorApiController doctorApi;

    /**
     * REST API controller for patient endpoints
     */
    @Autowired
    private PatientApiController patientApi;

    /**
     * REST API controller for prescription endpoints
     */
    @Autowired
    private PrescriptionApiController prescriptionApi;

    /**
     * Default constructor for Spring Boot test initialization.
     */
    public HealthcareSystemApplicationTests() {
        // Spring Boot will handle dependency injection
    }

    // Context loading test
    @Test
    void contextLoads() {
        // This test verifies that the Spring context loads successfully
        // If context fails to load, the test will fail before reaching this assertion
        assertThat(testHelper).isNotNull();
    }

    // Repository loading tests
    @Test
    void appointmentRepositoryLoads() {
        assertThat(appointmentRepo).isNotNull();
    }

    @Test
    void doctorRepositoryLoads() {
        assertThat(doctorRepo).isNotNull();
    }

    @Test
    void patientRepositoryLoads() {
        assertThat(patientRepo).isNotNull();
    }

    @Test
    void prescriptionRepositoryLoads() {
        assertThat(prescriptionRepo).isNotNull();
    }

    @Test
    void userRepositoryLoads() {
        assertThat(userRepo).isNotNull();
    }

    // Service loading tests
    @Test
    void appointmentServiceLoads() {
        assertThat(appointmentSvc).isNotNull();
    }

    @Test
    void doctorServiceLoads() {
        assertThat(doctorSvc).isNotNull();
    }

    @Test
    void patientServiceLoads() {
        assertThat(patientSvc).isNotNull();
    }

    @Test
    void prescriptionServiceLoads() {
        assertThat(prescriptionSvc).isNotNull();
    }

    @Test
    void userServiceLoads() {
        assertThat(userSvc).isNotNull();
    }

    // Controller loading tests
    @Test
    void appointmentControllerLoads() {
        assertThat(appointmentCtrl).isNotNull();
    }

    @Test
    void doctorControllerLoads() {
        assertThat(doctorCtrl).isNotNull();
    }

    @Test
    void patientControllerLoads() {
        assertThat(patientCtrl).isNotNull();
    }

    // API Controller loading tests
    @Test
    void appointmentApiControllerLoads() {
        assertThat(appointmentApi).isNotNull();
    }

    @Test
    void doctorApiControllerLoads() {
        assertThat(doctorApi).isNotNull();
    }

    @Test
    void patientApiControllerLoads() {
        assertThat(patientApi).isNotNull();
    }

    @Test
    void prescriptionApiControllerLoads() {
        assertThat(prescriptionApi).isNotNull();
    }

    // Database connectivity tests
    @Test
    void appointmentRepositoryConnectsToDatabase() {
        assertThat(appointmentRepo.count()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void doctorRepositoryConnectsToDatabase() {
        assertThat(doctorRepo.count()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void patientRepositoryConnectsToDatabase() {
        assertThat(patientRepo.count()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void prescriptionRepositoryConnectsToDatabase() {
        assertThat(prescriptionRepo.count()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void userRepositoryConnectsToDatabase() {
        assertThat(userRepo.count()).isGreaterThanOrEqualTo(0);
    }
}