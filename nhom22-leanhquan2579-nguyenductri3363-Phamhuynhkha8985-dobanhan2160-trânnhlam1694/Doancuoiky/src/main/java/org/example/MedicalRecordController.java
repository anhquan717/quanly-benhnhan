package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class MedicalRecordController {

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    // ── VIEW: Danh sách kết quả khám ──
    @GetMapping("/medical-records")
    public String showMedicalRecords(Model model) {
        List<MedicalRecord> records = medicalRecordRepository.findAll()
                .stream()
                .sorted((a, b) -> {
                    String ea = a.getExaminedAt() != null ? a.getExaminedAt() : "";
                    String eb = b.getExaminedAt() != null ? b.getExaminedAt() : "";
                    return eb.compareTo(ea);
                })
                .collect(Collectors.toList());

        model.addAttribute("records", records);
        model.addAttribute("totalRecords", records.size());
        return "medical-records-view";
    }


    // ── VIEW: Trang kết quả khám của bệnh nhân (lấy patientId từ session) ──
    @GetMapping("/patient/medical-records")
    public String showPatientMedicalRecords(HttpSession session, Model model) {
        // Kiểm tra đăng nhập
        if (session.getAttribute("userId") == null) return "redirect:/login";
        if (!"PATIENT".equals(session.getAttribute("userRole"))) return "redirect:/login";

        Long patientId = (Long) session.getAttribute("patientId");
        if (patientId == null) return "redirect:/patient-dashboard";

        List<MedicalRecord> records = medicalRecordRepository.findByPatientId(patientId);
        model.addAttribute("records", records);
        model.addAttribute("patientId", patientId);
        model.addAttribute("patientName", session.getAttribute("userName"));
        return "patient-medical-records-view";
    }

    // ── API: Lấy hồ sơ của bệnh nhân theo patientId (JSON) ──


    // ── API: Chi tiết 1 hồ sơ (cho modal) ──
    @GetMapping("/medical-records/{id}/detail")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRecordDetail(@PathVariable Long id) {
        MedicalRecord r = medicalRecordRepository.findById(id).orElse(null);
        if (r == null) return ResponseEntity.status(404).build();

        Map<String, Object> map = new HashMap<>();
        map.put("id",          r.getId());
        map.put("diagnosis",   r.getDiagnosis());
        map.put("symptoms",    r.getSymptoms());
        map.put("severity",    r.getSeverity());
        map.put("needsFollowUp",       r.getNeedsFollowUp());
        map.put("treatmentPlan",       r.getTreatmentPlan());
        map.put("examNotes",           r.getExamNotes());
        map.put("prescription",        r.getPrescription());
        map.put("prescriptionNote",    r.getPrescriptionNote());
        map.put("patientInstructions", r.getPatientInstructions());
        map.put("specialNotes",        r.getSpecialNotes());
        map.put("internalNotes",       r.getInternalNotes());
        map.put("examinedAt",          r.getExaminedAt());

        if (r.getPatient() != null) {
            map.put("patientName", r.getPatient().getFirstName() + " " + r.getPatient().getLastName());
            map.put("patientId",   r.getPatient().getId());
        }
        if (r.getDoctor() != null) {
            map.put("doctorName", r.getDoctor().getName());
            map.put("department", r.getDoctor().getDepartment());
        }

        return ResponseEntity.ok(map);
    }
    // ── GET: Trang kết quả khám của bệnh nhân (role=PATIENT) ──
    @GetMapping("/my-records")
    public String showMyRecords(HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        if (!"PATIENT".equals(session.getAttribute("userRole"))) return "redirect:/login";
        return "patient-medical-records-view";
    }

    // ── API: Lấy danh sách hồ sơ theo patientId (dùng cho JS fetch) ──
    @GetMapping("/medical-records/patient/{patientId}")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getRecordsByPatient(
            @PathVariable Long patientId,
            HttpSession session) {

        // Bảo vệ: PATIENT chỉ xem được record của chính mình
        String role = (String) session.getAttribute("userRole");
        if ("PATIENT".equals(role)) {
            Long sessionPatientId = (Long) session.getAttribute("patientId");
            if (sessionPatientId == null || !sessionPatientId.equals(patientId)) {
                return ResponseEntity.status(403).build();
            }
        }

        List<MedicalRecord> records = medicalRecordRepository
                .findByPatientIdOrderByExaminedAtDesc(patientId);

        List<Map<String, Object>> result = records.stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id",                  r.getId());
            map.put("diagnosis",           r.getDiagnosis());
            map.put("symptoms",            r.getSymptoms());
            map.put("severity",            r.getSeverity());
            map.put("needsFollowUp",       r.getNeedsFollowUp());
            map.put("treatmentPlan",       r.getTreatmentPlan());
            map.put("examNotes",           r.getExamNotes());
            map.put("prescription",        r.getPrescription());
            map.put("prescriptionNote",    r.getPrescriptionNote());
            map.put("patientInstructions", r.getPatientInstructions());
            map.put("examinedAt",          r.getExaminedAt());
            if (r.getDoctor() != null) {
                map.put("doctorName", r.getDoctor().getName());
                map.put("department", r.getDoctor().getDepartment());
            }
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}