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

@SpringBootTest
@ActiveProfiles("test")
class HealthcareSystemApplicationTests {

    // testHelper
    @Autowired
    private TestHelper testHelper;

    // repositories
    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private UserRepository userRepository;

    // services
    @Autowired
    private AppointmentService appointmentService;

    // Add other services that likely exist
    @Autowired
    private DoctorService doctorService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private UserService userService;

    // controllers
    @Autowired
    private AppointmentController appointmentController;

    @Autowired
    private DoctorController doctorController;

    @Autowired
    private PatientController patientController;

    // api controllers
    @Autowired
    private AppointmentApiController appointmentApiController;

    @Autowired
    private DoctorApiController doctorApiController;

    @Autowired
    private PatientApiController patientApiController;

    @Autowired
    private PrescriptionApiController prescriptionApiController;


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
        assertThat(appointmentRepository).isNotNull();
    }

    @Test
    void doctorRepositoryLoads() {
        assertThat(doctorRepository).isNotNull();
    }

    @Test
    void patientRepositoryLoads() {
        assertThat(patientRepository).isNotNull();
    }

    @Test
    void prescriptionRepositoryLoads() {
        assertThat(prescriptionRepository).isNotNull();
    }

    @Test
    void userRepositoryLoads() {
        assertThat(userRepository).isNotNull();
    }

    // Service loading tests
    @Test
    void appointmentServiceLoads() {
        assertThat(appointmentService).isNotNull();
    }

    @Test
    void doctorServiceLoads() {
        assertThat(doctorService).isNotNull();
    }

    @Test
    void patientServiceLoads() {
        assertThat(patientService).isNotNull();
    }

    @Test
    void prescriptionServiceLoads() {
        assertThat(prescriptionService).isNotNull();
    }

    @Test
    void userServiceLoads() {
        assertThat(userService).isNotNull();
    }

    // Controller loading tests
    @Test
    void appointmentControllerLoads() {
        assertThat(appointmentController).isNotNull();
    }

    @Test
    void doctorControllerLoads() {
        assertThat(doctorController).isNotNull();
    }

    @Test
    void patientControllerLoads() {
        assertThat(patientController).isNotNull();
    }

    // API Controller loading tests
    @Test
    void appointmentApiControllerLoads() {
        assertThat(appointmentApiController).isNotNull();
    }

    @Test
    void doctorApiControllerLoads() {
        assertThat(doctorApiController).isNotNull();
    }

    @Test
    void patientApiControllerLoads() {
        assertThat(patientApiController).isNotNull();
    }

    @Test
    void prescriptionApiControllerLoads() {
        assertThat(prescriptionApiController).isNotNull();
    }

    // Database connectivity tests
    @Test
    void appointmentRepositoryConnectsToDatabase() {
        assertThat(appointmentRepository.count()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void doctorRepositoryConnectsToDatabase() {
        assertThat(doctorRepository.count()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void patientRepositoryConnectsToDatabase() {
        assertThat(patientRepository.count()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void prescriptionRepositoryConnectsToDatabase() {
        assertThat(prescriptionRepository.count()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void userRepositoryConnectsToDatabase() {
        assertThat(userRepository.count()).isGreaterThanOrEqualTo(0);
    }
}