package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ExamineController {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private MedicalRecordRepository medicalRecordRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ── GET: Trang khám bệnh ──
    @GetMapping("/doctor/examine")
    public String showExaminePage(@RequestParam Long appointmentId, Model model) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null) return "redirect:/today-appointments";
        if (!"Confirmed".equals(appointment.getStatus())) return "redirect:/today-appointments";

        Patient patient = appointment.getPatient();

        List<Appointment> pastAppointments = List.of();
        if (patient != null) {
            pastAppointments = appointmentRepository.findByPatientId(patient.getId())
                    .stream()
                    .filter(a -> !a.getId().equals(appointmentId))
                    .sorted((a, b) -> {
                        int cmp = b.getAppointmentDate().compareTo(a.getAppointmentDate());
                        return cmp != 0 ? cmp : b.getAppointmentTime().compareTo(a.getAppointmentTime());
                    })
                    .limit(10)
                    .collect(Collectors.toList());
        }

        model.addAttribute("appointment", appointment);
        model.addAttribute("patient", patient);
        model.addAttribute("pastAppointments", pastAppointments);
        return "examine-view";
    }

    // ── POST: Hoàn thành khám ──
    @PostMapping("/doctor/examine/{appointmentId}/complete")
    @ResponseBody
    public ResponseEntity<?> completeExamination(
            @PathVariable Long appointmentId,
            @RequestBody Map<String, Object> body) {
        try {
            Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow();
            if (!"Confirmed".equals(appointment.getStatus())) {
                return ResponseEntity.badRequest().body("Lịch hẹn phải ở trạng thái Confirmed");
            }

            MedicalRecord record = medicalRecordRepository
                    .findByAppointmentId(appointmentId)
                    .orElse(new MedicalRecord());

            record.setAppointment(appointment);
            record.setPatient(appointment.getPatient());
            record.setDoctor(appointment.getDoctor());

            // ── Kết quả khám ──
            record.setDiagnosis(getStr(body, "diagnosis"));
            record.setSymptoms(getStr(body, "symptoms"));
            record.setSeverity(getStr(body, "severity"));
            record.setNeedsFollowUp(Boolean.parseBoolean(body.getOrDefault("needsFollowUp", "false").toString()));
            record.setTreatmentPlan(getStr(body, "treatmentPlan"));
            record.setExamNotes(getStr(body, "examNotes"));

            // ── Đơn thuốc ──
            Object medicines = body.get("medicines");
            if (medicines != null) {
                record.setPrescription(objectMapper.writeValueAsString(medicines));
            }
            record.setPrescriptionNote(getStr(body, "prescriptionNote"));

            // ── Ghi chú bác sĩ ──
            record.setPatientInstructions(getStr(body, "patientInstructions"));
            record.setSpecialNotes(getStr(body, "specialNotes"));
            record.setInternalNotes(getStr(body, "internalNotes"));

            medicalRecordRepository.save(record);

            appointment.setStatus("Completed");
            appointmentRepository.save(appointment);

            Patient patient = appointment.getPatient();
            if (patient != null) {
                patient.setLastAppointment(appointment.getAppointmentDate());
                patientRepository.save(patient);
            }

            return ResponseEntity.ok(Map.of("message", "Khám xong!", "recordId", record.getId()));

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi: " + e.getMessage());
        }
    }

    private String getStr(Map<String, Object> body, String key) {
        Object val = body.get(key);
        return val != null ? val.toString() : "";
    }
}