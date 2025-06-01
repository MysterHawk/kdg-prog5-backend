package be.kdg.prog5.hcs;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.repository.*;
import be.kdg.prog5.hcs.security.UserService;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class TestHelper {
    public static final String ADMIN_USER = "sarah_connor";
    public static final String DOCTOR_USER = "greg_house";
    public static final String PATIENT_USER = "john_doe";

    private static final String[] PRESCRIPTION_NAMES = {
            "Amoxicillin", "Ibuprofen", "Lisinopril", "Metformin", "Atorvastatin",
            "Omeprazole", "Levothyroxine", "Azithromycin", "Hydrochlorothiazide", "Gabapentin",
            "Sertraline", "Prednisone", "Losartan", "Albuterol", "Tramadol",
            "Aspirin", "Ciprofloxacin", "Clonazepam", "Fluoxetine", "Warfarin",
            "Metoprolol", "Acetaminophen", "Cephalexin", "Doxycycline", "Pantoprazole"
    };

    private static final String[] PRESCRIPTION_DESCRIPTIONS = {
            "Take twice daily with food",
            "Take as needed for pain relief",
            "Take once daily in the morning",
            "Take with meals to reduce nausea",
            "Take at bedtime",
            "Take on empty stomach 30 minutes before meals",
            "Take every 8 hours until finished",
            "Apply topically to affected area",
            "Take with plenty of water",
            "Dissolve under tongue as needed",
            "Take with full glass of water",
            "Use as directed by physician",
            "Take consistently at same time each day",
            "May cause drowsiness, avoid driving",
            "Complete full course even if feeling better",
            "Take with or without food",
            "Store in refrigerator",
            "Shake well before use",
            "Do not crush or chew tablets",
            "Monitor blood pressure regularly while taking",
            "Avoid alcohol while taking this medication",
            "Take 1 hour before or 2 hours after meals",
            "Use inhaler as needed for breathing difficulty",
            "Take with calcium supplement if prescribed",
            "Limit sun exposure while taking this medication"
    };

    // used in the generation of prescriptions
    private final Random random = new Random();

    @Autowired
    private PrescriptionRepository prescriptionRepository;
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

    public void cleanUp() {
        prescriptionRepository.deleteAll();
        appointmentRepository.deleteAll();
        userRepository.deleteAll();
        patientRepository.deleteAll();
        doctorRepository.deleteAll();
    }

    private User createUser(String name, String surname, Gender gender, UserRole role) {
        return userService.createNewUser(
                name + "_" + surname,
                "pass",
                name + "." + surname + "@example.com",
                name,
                surname,
                gender,
                LocalDate.now(),
                role
        );
    }

    public List<Patient> createPatients() {
        List<Patient> patients = new ArrayList<>();

        patients.add(createUser("john", "doe", Gender.MALE, UserRole.PATIENT).getPatient());
        patients.add(createUser("merlin", "monroe", Gender.FEMALE, UserRole.PATIENT).getPatient());
        patients.add(createUser("jane", "silverstone", Gender.OTHER, UserRole.PATIENT).getPatient());

        return patients;
    }

    public List<Doctor> createDoctors() {
        List<Doctor> doctors = new ArrayList<>();

        doctors.add(createUser("greg", "house", Gender.MALE, UserRole.DOCTOR).getDoctor());
        doctors.add(createUser("amelia", "shepherd", Gender.FEMALE, UserRole.DOCTOR).getDoctor());
        doctors.add(createUser("alex", "karabiner", Gender.OTHER, UserRole.DOCTOR).getDoctor());
        doctors.add(createUser("jessica", "preston", Gender.FEMALE, UserRole.DOCTOR).getDoctor());

        return doctors;
    }

    public void createUserAdmin() {
        createUser("sarah", "connor", Gender.FEMALE, UserRole.ADMIN);
    }

    private Appointment createAppointment(Doctor doctor, Patient patient, String location) {
        return appointmentRepository.save(new Appointment(
                        null,
                        doctor,
                        patient,
                        LocalDateTime.now(),
                        null,
                        location
                )
        );
    }

    public List<Appointment> createAppointments(List<Doctor> doctors, List<Patient> patients) {
        List<Appointment> appointments = new ArrayList<>();

        final Doctor firstDoctor = doctors.getFirst();
        final Patient firstPatient = patients.getFirst();

        final Doctor secondDoctor = doctors.get(1);
        final Patient secondPatient = patients.get(1);

        final Doctor thirdDoctor = doctors.get(2);
        final Patient thirdPatient = patients.getLast();

        appointments.add(createAppointment(firstDoctor, firstPatient, "room 202"));
        appointments.add(createAppointment(firstDoctor, secondPatient, "room 203"));
        appointments.add(createAppointment(secondDoctor, firstPatient, "room 204"));
        appointments.add(createAppointment(secondDoctor, secondPatient, "room 205"));
        appointments.add(createAppointment(thirdDoctor, firstPatient, "room 206"));
        appointments.add(createAppointment(thirdDoctor, thirdPatient, "room 207"));

        return appointments;
    }

    public List<AppointmentDto> convertJsonToAppointmentDto(String jsonResponse) throws JsonProcessingException {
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

    public String getCurrentDate() {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return LocalDate.now().format(formatter);
    }

    public String getCurrentYear() {
        return String.valueOf(LocalDate.now().getYear());
    }

    public String getCurrentTime() {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return LocalTime.now().format(formatter);
    }

    private Prescription createPrescription(Appointment appointment) {
        String randomName = PRESCRIPTION_NAMES[random.nextInt(PRESCRIPTION_NAMES.length)];
        String randomDescription = PRESCRIPTION_DESCRIPTIONS[random.nextInt(PRESCRIPTION_DESCRIPTIONS.length)];
        PrescriptionType type = PrescriptionType.values()[random.nextInt(PrescriptionType.values().length)];

        return prescriptionRepository.save(new Prescription(
                null,
                randomName,
                random.nextInt(1, 10),
                randomDescription,
                type,
                appointment)
        );
    }

    public List<List<Prescription>> createPrescriptions(List<Appointment> appointments) {
        List<List<Prescription>> prescriptions = new ArrayList<>();

        for (Appointment appointment : appointments) {
            List<Prescription> prescriptionList = new ArrayList<>();

            // Generate 1-5 prescriptions per appointment randomly
            int numPrescriptions = random.nextInt(1, 6);

            for (int i = 0; i < numPrescriptions; i++) {
                prescriptionList.add(createPrescription(appointment));
            }

            prescriptions.add(prescriptionList);
        }

        return prescriptions;
    }


}
