package be.kdg.prog5.hcs;

import be.kdg.prog5.hcs.controller.viewmodel.NewUserViewModel;
import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.repository.*;
import be.kdg.prog5.hcs.security.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static be.kdg.prog5.hcs.constants.PrescriptionTestData.PRESCRIPTION_DESCRIPTIONS;
import static be.kdg.prog5.hcs.constants.PrescriptionTestData.PRESCRIPTION_NAMES;

/**
 * Class that contains helper methods for the tests.
 */
@Component
@SuppressWarnings({"PMD.TestClassWithoutTestCases", "PMD.TooManyMethods"})
public class TestHelper {
    /**
     * Random instance for generating random data in tests.
     */
    // used in the generation of prescriptions
    private final Random random;

    /**
     * Repository for managing prescription data persistence
     */
    @Autowired
    private PrescriptionRepository prescriptionRepo;
    /**
     * Repository for managing appointment data persistence
     */
    @Autowired
    private AppointmentRepository appointmentRepo;
    /**
     * Repository for managing user authentication data
     */
    @Autowired
    private PatientRepository patientRepo;
    /**
     * Repository for managing patient data persistence
     */
    @Autowired
    private DoctorRepository doctorRepo;
    /**
     * Repository for managing user authentication data
     */
    @Autowired
    private UserService userSvc;
    /**
     * Repository for managing user authentication data
     */
    @Autowired
    private UserRepository userRepo;

    /**
     * Constructor for TestHelper
     */
    public TestHelper() {
        random = new Random();
    }

    /**
     * Cleans up the database.
     */
    public void cleanUp() {
        this.prescriptionRepo.deleteAll();
        this.appointmentRepo.deleteAll();
        this.userRepo.deleteAll();
        this.patientRepo.deleteAll();
        this.doctorRepo.deleteAll();
    }

    /**
     * Helper method to create a user
     *
     * @return the created user
     */
    private User createUser(final String name, final String surname, final Gender gender, final UserRole role) {
        return this.userSvc.createNewUser(
                new NewUserViewModel(
                        name,
                        surname,
                        name + "." + surname + "@example.com",
                        gender.toString(),
                        LocalDate.now().toString(),
                        name + "_" + surname,
                        "pass"
                ),
                role
        );
    }

    /**
     * Helper method to create patients
     *
     * @return the created patients
     */
    public List<Patient> createPatients() {
        final List<Patient> patients = new ArrayList<>();

        patients.add(this.createUser("john", "doe", Gender.MALE, UserRole.PATIENT).getPatient());
        patients.add(this.createUser("merlin", "monroe", Gender.FEMALE, UserRole.PATIENT).getPatient());
        patients.add(this.createUser("jane", "silverstone", Gender.OTHER, UserRole.PATIENT).getPatient());

        return patients;
    }

    /**
     * Helper method to create doctors
     *
     * @return the created doctors
     */
    public List<Doctor> createDoctors() {
        final List<Doctor> doctors = new ArrayList<>();

        doctors.add(this.createUser("greg", "house", Gender.MALE, UserRole.DOCTOR).getDoctor());
        doctors.add(this.createUser("amelia", "shepherd", Gender.FEMALE, UserRole.DOCTOR).getDoctor());
        doctors.add(this.createUser("alex", "karabiner", Gender.OTHER, UserRole.DOCTOR).getDoctor());
        doctors.add(this.createUser("jessica", "preston", Gender.FEMALE, UserRole.DOCTOR).getDoctor());

        return doctors;
    }

    /**
     * Helper method to create an admin
     */
    public void createUserAdmin() {
        this.createUser("sarah", "connor", Gender.FEMALE, UserRole.ADMIN);
    }

    private Appointment createAppointment(final Doctor doctor, final Patient patient, final String location) {
        return this.appointmentRepo.save(new Appointment(
                        null,
                        doctor,
                        patient,
                        LocalDateTime.now(),
                        null,
                        location
                )
        );
    }

    /**
     * Helper method to create appointments
     *
     * @param doctors  list of doctors
     * @param patients list of patients
     * @return the created appointments
     */
    public List<Appointment> createAppointments(final List<Doctor> doctors, final List<Patient> patients) {
        final List<Appointment> appointments = new ArrayList<>();

        final Doctor firstDoctor = doctors.getFirst();
        final Patient firstPatient = patients.getFirst();

        final Doctor secondDoctor = doctors.get(1);
        final Patient secondPatient = patients.get(1);

        final Doctor thirdDoctor = doctors.get(2);
        final Patient thirdPatient = patients.getLast();

        appointments.add(this.createAppointment(firstDoctor, firstPatient, "room 202"));
        appointments.add(this.createAppointment(firstDoctor, secondPatient, "room 203"));
        appointments.add(this.createAppointment(secondDoctor, firstPatient, "room 204"));
        appointments.add(this.createAppointment(secondDoctor, secondPatient, "room 205"));
        appointments.add(this.createAppointment(thirdDoctor, firstPatient, "room 206"));
        appointments.add(this.createAppointment(thirdDoctor, thirdPatient, "room 207"));

        return appointments;
    }

    /**
     * Helper method to create appointments with prescriptions
     *
     * @param doctors  list of doctors
     * @param patients list of patients
     * @return the created appointments with prescriptions
     */
    public List<Appointment> createAppointmentsWithPrescriptions(final List<Doctor> doctors, final List<Patient> patients) {
        final List<Appointment> appointments = createAppointments(doctors, patients);
        return this.addPrescriptionsToAppointments(appointments);
    }

    /**
     * Helper method to generate a random prescription for appointment
     *
     * @param appointment appointment to create prescription for
     * @return prescription created for appointment
     */
    private Prescription createPrescription(final Appointment appointment) {
        final String randomName = PRESCRIPTION_NAMES[this.random.nextInt(PRESCRIPTION_NAMES.length)];
        final String randomDescription = PRESCRIPTION_DESCRIPTIONS[this.random.nextInt(PRESCRIPTION_DESCRIPTIONS.length)];
        final PrescriptionType type = PrescriptionType.values()[this.random.nextInt(PrescriptionType.values().length)];

        return this.prescriptionRepo.save(new Prescription(
                null,
                randomName,
                this.random.nextInt(1, 10),
                randomDescription,
                type,
                appointment)
        );
    }

    /**
     * Helper method to create prescriptions for appointments
     *
     * @param appointments appointments to create prescriptions for
     * @return list of prescriptions created for appointments
     */
    public List<List<Prescription>> createPrescriptions(final List<Appointment> appointments) {
        final List<List<Prescription>> prescriptions = new ArrayList<>(appointments.size());
        final List<Prescription> reusableList = new ArrayList<>();

        for (final Appointment appointment : appointments) {
            reusableList.clear(); // Reset for reuse
            final int numPrescriptions = this.random.nextInt(2, 6);

            for (int i = 0; i < numPrescriptions; i++) {
                reusableList.add(this.createPrescription(appointment));
            }

            prescriptions.add(new ArrayList<>(reusableList)); // Copy the contents
        }

        return prescriptions;
    }

    /**
     * Helper method to add prescriptions to appointments
     *
     * @param appointments appointments to add prescriptions to
     * @return list of appointments with prescriptions added
     */
    public List<Appointment> addPrescriptionsToAppointments(final List<Appointment> appointments) {
        return appointments.stream()
                .peek(app -> {
                    final int numPrescriptions = this.random.nextInt(2, 6);
                    final List<Prescription> prescriptions = IntStream.range(0, numPrescriptions)
                            .mapToObj(i -> this.createPrescription(app))
                            .toList();
                    app.setPrescriptions(prescriptions);
                })
                .toList();
    }
}
