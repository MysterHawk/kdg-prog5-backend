package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    @Query("select a.patient from Appointment a where a.doctor = ?1")
    List<Patient> findAllByDoctor(Doctor doctor);
    List<Appointment> findAllByPatient(Patient patient);
    @Query("select a from Appointment a join fetch a.prescriptions p where a = ?1")
    Appointment findById(Appointment appointment);
    @Query("select a from Appointment a join fetch a.prescriptions join fetch a.doctor join fetch a.patient")
    List<Appointment> getAll();
}
