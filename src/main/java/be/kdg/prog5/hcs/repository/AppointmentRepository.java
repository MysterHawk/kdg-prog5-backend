package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    @Query("select a.patient from Appointment a where a.doctor = ?1")
    List<Patient> findAllByDoctor(Doctor doctor);
    List<Appointment> findAllByPatient(Patient patient);
    @Query("select a from Appointment a join fetch a.prescriptions p where a = ?1")
    Appointment findById(Appointment appointment);

    @Query("select a from Appointment a " +
            "left join fetch a.prescriptions " +
            "join fetch a.doctor " +
            "join fetch a.patient " +
            "where (:searchTerm is null or " +
            "   a.patient.name ilike %:searchTerm% or " +
            "   a.patient.surname ilike %:searchTerm% or " +
            "   a.patient.email ilike %:searchTerm% or " +
            "   a.doctor.name ilike %:searchTerm% or " +
            "   a.doctor.surname ilike %:searchTerm% or " +
            "   a.doctor.email ilike %:searchTerm% or " +
            "   lower(concat(a.patient.name, ' ', a.patient.surname)) like lower(concat('%', :searchTerm, '%')) or " +
            "   lower(concat(a.doctor.name, ' ', a.doctor.surname)) like lower(concat('%', :searchTerm, '%')) or " +
            "   to_char(a.dateAppointment, 'DD-MM-YYYY') ilike %:searchTerm% or " +
            "   to_char(a.dateAppointment, 'YYYY') ilike %:searchTerm% or " +
            "   to_char(a.dateAppointment, 'HH24:MI') ilike %:searchTerm% or " +
            "   a.location ilike %:searchTerm%) " +
            "and (:patientId is null or a.patient.id = :patientId) " +
            "and (:doctorId is null or a.doctor.id = :doctorId)")
    List<Appointment> searchAppointments(@Param("searchTerm") String searchTerm,
                                         @Param("patientId") Integer patientId,
                                         @Param("doctorId") Integer doctorId);

    default List<Appointment> searchAllAppointmentsForPatient(String searchTerm, Integer patientId) {
        return searchAppointments(searchTerm, patientId, null);
    }

    default List<Appointment> searchAllAppointmentsForDoctor(String searchTerm, Integer doctorId) {
        return searchAppointments(searchTerm, null, doctorId);
    }

    default List<Appointment> searchAllAppointments(String searchTerm) {
        return searchAppointments(searchTerm, null, null);
    }

    @Query("select a from Appointment a where a.doctor = :doctor and a.patient = :patient and DATE_TRUNC('second', CAST(a.dateAppointment AS timestamp)) = DATE_TRUNC('second', CAST(:dateAppointment AS timestamp)) and a.location = :location")
    Optional<Appointment> findByDoctorAndPatientAndDateAppointmentAndLocation(
            @Param("doctor") Doctor doctor,
            @Param("patient") Patient patient,
            @Param("dateAppointment") LocalDateTime dateAppointment,
            @Param("location") String location
    );

    Optional<Appointment> findByIdAndPatientId(Integer appointmentId, Integer patientId);

    Optional<Appointment> findByIdAndDoctorId(Integer appointmentId, Integer doctorId);

//    -- for testing --

    List<Appointment> getAppointmentByDoctor(Doctor doctor);

    List<Appointment> getAppointmentByPatient(Patient patient);

//    -- for admin testing on search appointments --

    List<Appointment> findAllByPatientName(String name);

    List<Appointment> findAllByPatientSurname(String surname);

    List<Appointment> findAllByPatientEmail(String email);

    List<Appointment> findAllByDoctorName(String name);

    List<Appointment> findAllByDoctorSurname(String surname);

    List<Appointment> findAllByDoctorEmail(String email);

    List<Appointment> findAllByPatientNameAndPatientSurname(String name, String surname);

    List<Appointment> findAllByDoctorNameAndDoctorSurname(String name, String surname);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'DD-MM-YYYY') ilike :dateAppointment")
    List<Appointment> findByDateAppointment(String dateAppointment);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'YYYY') ilike :year")
    List<Appointment> findByYear(String year);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'HH24:MI') ilike :time")
    List<Appointment> findByTime(String time);

    List<Appointment> findByLocation(String location);

//    -- for doctor testing on search appointments --

    List<Appointment> findAllByPatientNameAndDoctor(String name, Doctor doctor);

    List<Appointment> findAllByPatientSurnameAndDoctor(String surname, Doctor doctor);

    List<Appointment> findAllByPatientEmailAndDoctor(String email, Doctor doctor);

    List<Appointment> findAllByDoctorNameAndDoctor(String name, Doctor doctor);

    List<Appointment> findAllByDoctorSurnameAndDoctor(String surname, Doctor doctor);

    List<Appointment> findAllByDoctorEmailAndDoctor(String email, Doctor doctor);

    List<Appointment> findAllByPatientNameAndPatientSurnameAndDoctor(String name, String surname, Doctor doctor);

    List<Appointment> findAllByDoctorNameAndDoctorSurnameAndDoctor(String name, String surname, Doctor doctor);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'DD-MM-YYYY') ilike :dateAppointment AND a.doctor = :doctor")
    List<Appointment> findByDateAppointmentAndDoctor(String dateAppointment, Doctor doctor);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'YYYY') ilike :year AND a.doctor = :doctor")
    List<Appointment> findByYearAndDoctor(String year, Doctor doctor);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'HH24:MI') ilike :time AND a.doctor = :doctor")
    List<Appointment> findByTimeAndDoctor(String time, Doctor doctor);

    List<Appointment> findByLocationAndDoctor(String location, Doctor doctor);

    //    -- for patient testing on search appointments --

    List<Appointment> findAllByPatientNameAndPatient(String name, Patient patient);

    List<Appointment> findAllByPatientSurnameAndPatient(String surname, Patient patient);

    List<Appointment> findAllByPatientEmailAndPatient(String email, Patient patient);

    List<Appointment> findAllByDoctorNameAndPatient(String name, Patient patient);

    List<Appointment> findAllByDoctorSurnameAndPatient(String surname, Patient patient);

    List<Appointment> findAllByDoctorEmailAndPatient(String email, Patient patient);

    List<Appointment> findAllByPatientNameAndPatientSurnameAndPatient(String name, String surname, Patient patient);

    List<Appointment> findAllByDoctorNameAndDoctorSurnameAndPatient(String name, String surname, Patient patient);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'DD-MM-YYYY') ilike :dateAppointment and a.patient = :patient")
    List<Appointment> findByDateAppointmentAndPatient(String dateAppointment, Patient patient);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'YYYY') ilike :year and a.patient = :patient")
    List<Appointment> findByYearAndPatient(String year, Patient patient);

    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'HH24:MI') ilike :time and a.patient = :patient")
    List<Appointment> findByTimeAndPatient(String time, Patient patient);

    List<Appointment> findByLocationAndPatient(String location, Patient patient);

    // -- for api rest controller testing

    List<Appointment> findAllAppointmentsByDoctor(Doctor doctor);

    List<Appointment> findAllAppointmentsByPatient(Patient patient);
}
