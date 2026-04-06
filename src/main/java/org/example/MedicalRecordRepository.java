package org.example;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    // Tìm kết quả khám theo lịch hẹn
    Optional<MedicalRecord> findByAppointmentId(Long appointmentId);

    // Lấy toàn bộ lịch sử khám của bệnh nhân
    List<MedicalRecord> findByPatientIdOrderByExaminedAtDesc(Long patientId);
    List<MedicalRecord> findByPatientId(Long patientId);
}