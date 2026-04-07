package org.example;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Lấy lịch hẹn theo bệnh nhân
    List<Appointment> findByPatientId(Long patientId);

    // Lấy lịch hẹn theo bác sĩ
    List<Appointment> findByDoctorId(Long doctorId);

    // Lấy theo trạng thái
    List<Appointment> findByStatus(String status);

    // Lấy lịch hẹn theo bác sĩ + trạng thái
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, String status);

    // Đếm số lịch đã đặt theo bác sĩ + ngày + giờ (để kiểm tra slot)
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.appointmentTime = :time AND a.status != 'Cancelled'")
    int countByDoctorAndDateAndTime(@Param("doctorId") Long doctorId,
                                    @Param("date") String date,
                                    @Param("time") String time);

    @Query("SELECT a.appointmentTime FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.status != 'Cancelled'")
    List<String> findBookedTimesByDoctorAndDate(@Param("doctorId") Long doctorId,
                                                @Param("date") String date);

    // Lấy tất cả lịch hẹn theo ngày
    @Query("SELECT a FROM Appointment a WHERE a.appointmentDate = :date ORDER BY a.appointmentTime ASC")
    List<Appointment> findByDate(@Param("date") String date);

    // Lấy lịch hôm nay theo bác sĩ
    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date ORDER BY a.appointmentTime ASC")
    List<Appointment> findByDoctorIdAndDate(@Param("doctorId") Long doctorId, @Param("date") String date);
}