package org.example;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByPatientIdOrderByPrescribedAtDesc(Long patientId);

    List<Prescription> findByDoctorIdOrderByPrescribedAtDesc(Long doctorId);

    Optional<Prescription> findByAppointmentId(Long appointmentId);

    List<Prescription> findByStatusOrderByPrescribedAtDesc(String status);

    @Query("SELECT p FROM Prescription p ORDER BY p.prescribedAt DESC")
    List<Prescription> findAllOrderByPrescribedAtDesc();
}