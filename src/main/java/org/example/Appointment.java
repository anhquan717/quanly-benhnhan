package org.example;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    private String appointmentDate; // format: yyyy-MM-dd
    private String appointmentTime; // format: HH:mm

    private String reason;          // Lý do khám
    private String notes;           // Ghi chú thêm

    // Pending → Confirmed → Completed (hoặc Cancelled)
    private String status = "Pending";

    private String createdAt;       // Thời điểm tạo lịch

    // "Normal" = lịch thường | "Follow-up" = tái khám do bác sĩ tạo
    private String appointmentCategory = "Normal";

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now().toString();
        if (this.status == null) this.status = "Pending";
        if (this.appointmentCategory == null) this.appointmentCategory = "Normal";
    }

    // ── Getters & Setters ──
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public String getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }

    public String getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getAppointmentCategory() { return appointmentCategory; }
    public void setAppointmentCategory(String appointmentCategory) { this.appointmentCategory = appointmentCategory; }
}