package org.example;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "prescriptions")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã đơn thuốc dạng RX-000001
    @Column(name = "prescription_code", unique = true)
    private String prescriptionCode;

    // Ngày kê đơn (ISO string: yyyy-MM-dd'T'HH:mm:ss)
    @Column(name = "prescribed_at")
    private String prescribedAt;

    // Liên kết lịch khám (nullable – có thể tạo độc lập)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    // Bác sĩ kê đơn
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    // Bệnh nhân
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    // Danh sách thuốc lưu dạng JSON
    // [{"name":"Paracetamol","dosage":"500mg","quantity":20,"morning":1,"noon":0,"evening":1,"days":7,"note":""}]
    @Column(name = "medicines", columnDefinition = "TEXT")
    private String medicines;

    // Chẩn đoán tóm tắt
    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    // Ghi chú tổng quát
    @Column(name = "general_note", columnDefinition = "TEXT")
    private String generalNote;

    // Trạng thái: ACTIVE | CANCELLED
    @Column(name = "status")
    private String status = "ACTIVE";

    // ── Getters / Setters ──

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPrescriptionCode() { return prescriptionCode; }
    public void setPrescriptionCode(String prescriptionCode) { this.prescriptionCode = prescriptionCode; }

    public String getPrescribedAt() { return prescribedAt; }
    public void setPrescribedAt(String prescribedAt) { this.prescribedAt = prescribedAt; }

    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public String getMedicines() { return medicines; }
    public void setMedicines(String medicines) { this.medicines = medicines; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getGeneralNote() { return generalNote; }
    public void setGeneralNote(String generalNote) { this.generalNote = generalNote; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Helper: auto-generate code
    public static String generateCode(Long id) {
        return "RX-" + String.format("%06d", id);
    }
}