package org.example;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_records")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    // ── KẾT QUẢ KHÁM ──
    @Column(length = 2000)
    private String diagnosis;           // Chẩn đoán chính ⭐

    @Column(length = 2000)
    private String symptoms;            // Triệu chứng (JSON array hoặc text)

    @Column(length = 500)
    private String severity;            // Mức độ: Nhẹ / Trung bình / Nặng

    private Boolean needsFollowUp;      // Có cần tái khám không

    @Column(length = 2000)
    private String treatmentPlan;       // Hướng điều trị

    @Column(length = 2000)
    private String examNotes;           // Kết luận khám (ghi chú bác sĩ)

    // ── ĐƠN THUỐC ──
    @Column(length = 5000)
    private String prescription;        // JSON array các thuốc

    @Column(length = 1000)
    private String prescriptionNote;    // Hướng dẫn dùng thuốc

    // ── GHI CHÚ BÁC SĨ ──
    @Column(length = 1000)
    private String patientInstructions; // Dặn dò bệnh nhân

    @Column(length = 1000)
    private String specialNotes;        // Lưu ý đặc biệt (dị ứng, bệnh nền...)

    @Column(length = 1000)
    private String internalNotes;       // Ghi chú nội bộ (không hiển thị cho BN)

    private String examinedAt;

    @PrePersist
    public void prePersist() {
        this.examinedAt = LocalDateTime.now().toString();
    }

    // ── Getters & Setters ──
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public Boolean getNeedsFollowUp() { return needsFollowUp; }
    public void setNeedsFollowUp(Boolean needsFollowUp) { this.needsFollowUp = needsFollowUp; }

    public String getTreatmentPlan() { return treatmentPlan; }
    public void setTreatmentPlan(String treatmentPlan) { this.treatmentPlan = treatmentPlan; }

    public String getExamNotes() { return examNotes; }
    public void setExamNotes(String examNotes) { this.examNotes = examNotes; }

    public String getPrescription() { return prescription; }
    public void setPrescription(String prescription) { this.prescription = prescription; }

    public String getPrescriptionNote() { return prescriptionNote; }
    public void setPrescriptionNote(String prescriptionNote) { this.prescriptionNote = prescriptionNote; }

    public String getPatientInstructions() { return patientInstructions; }
    public void setPatientInstructions(String patientInstructions) { this.patientInstructions = patientInstructions; }

    public String getSpecialNotes() { return specialNotes; }
    public void setSpecialNotes(String specialNotes) { this.specialNotes = specialNotes; }

    public String getInternalNotes() { return internalNotes; }
    public void setInternalNotes(String internalNotes) { this.internalNotes = internalNotes; }

    public String getExaminedAt() { return examinedAt; }
    public void setExaminedAt(String examinedAt) { this.examinedAt = examinedAt; }
}