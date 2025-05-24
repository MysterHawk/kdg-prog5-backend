package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
            "join fetch a.prescriptions " +
            "join fetch a.doctor " +
            "join fetch a.patient " +
            "where ((a.patient.name like %?1% or a.patient.surname like %?1% or a.patient.email like %?1% ) " +
            "or LOWER(CONCAT(a.patient.name, ' ', a.patient.surname)) LIKE %?1%" +
            "or (a.doctor.name like %?1% or a.doctor.surname like %?1% or a.doctor.email like %?1%)" +
            "or LOWER(CONCAT(a.doctor.name, ' ', a.doctor.surname)) LIKE %?1%" +
            "or TO_CHAR(a.dateAppointment, 'dd-MM-yyyy') like %?1% " +
            "or TO_CHAR(a.dateAppointment, 'yyyy') like %?1%  " +
            "or TO_CHAR(a.dateAppointment, 'HH24:MI') like %?1%" +  // time format in 24h and minutes
            "or a.location like %?1% )" +
            "and a.patient.id = :patientId")
    List<Appointment> searchAllAppointmentsForPatient(String searchTerm, @Param("patientId") Integer patientId);

    @Query("select a from Appointment a " +
            "join fetch a.prescriptions " +
            "join fetch a.doctor " +
            "join fetch a.patient " +
            "where ((a.patient.name like %?1% or a.patient.surname like %?1% or a.patient.email like %?1% ) " +
            "or LOWER(CONCAT(a.patient.name, ' ', a.patient.surname)) LIKE %?1%" +
            "or (a.doctor.name like %?1% or a.doctor.surname like %?1% or a.doctor.email like %?1%)" +
            "or LOWER(CONCAT(a.doctor.name, ' ', a.doctor.surname)) LIKE %?1%" +
            "or TO_CHAR(a.dateAppointment, 'dd-MM-yyyy') like %?1% " +
            "or TO_CHAR(a.dateAppointment, 'yyyy') like %?1%  " +
            "or TO_CHAR(a.dateAppointment, 'HH24:MI') like %?1%" +  // time format in 24h and minutes
            "or a.location like %?1% )" +
            "and a.doctor.id = :doctorId")
    List<Appointment> searchAllAppointmentsForDoctor(String searchTerm, @Param("doctorId") Integer doctorId);

    @Query("select a from Appointment a " +
            "join fetch a.prescriptions " +
            "join fetch a.doctor " +
            "join fetch a.patient " +
            "where (a.patient.name like %?1% or a.patient.surname like %?1% or a.patient.email like %?1% ) " +
            "or LOWER(CONCAT(a.patient.name, ' ', a.patient.surname)) LIKE %?1%" +
            "or (a.doctor.name like %?1% or a.doctor.surname like %?1% or a.doctor.email like %?1%)" +
            "or LOWER(CONCAT(a.doctor.name, ' ', a.doctor.surname)) LIKE %?1%" +
            "or TO_CHAR(a.dateAppointment, 'dd-MM-yyyy') like %?1% " +
            "or TO_CHAR(a.dateAppointment, 'yyyy') like %?1%  " +
            "or TO_CHAR(a.dateAppointment, 'HH24:MI') like %?1%" +  // time format in 24h and minutes
            "or a.location like %?1%")
    List<Appointment> searchAllAppointments(String searchTerm);

    Optional<Appointment> findByDoctorAndPatientAndDateAppointmentAndLocation(
            Doctor doctor,
            Patient patient,
            LocalDateTime dateAppointment,
            String location
    );

    Optional<Appointment> findByIdAndPatientId(Integer appointmentId, Integer patientId);
}
