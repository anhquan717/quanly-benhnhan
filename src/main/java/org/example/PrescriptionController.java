package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class PrescriptionController {

    @Autowired private PrescriptionRepository prescriptionRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private AppointmentRepository appointmentRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ══════════════════════════════════════════════
    // ── VIEW: Trang quản lý kê thuốc (bác sĩ) ──
    // ══════════════════════════════════════════════
    @GetMapping("/prescriptions")
    public String showPrescriptionPage(Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        List<Prescription> all = prescriptionRepository.findAllOrderByPrescribedAtDesc();

        long activeCount    = all.stream().filter(p -> "ACTIVE".equals(p.getStatus())).count();
        long cancelledCount = all.stream().filter(p -> "CANCELLED".equals(p.getStatus())).count();
        String today = java.time.LocalDate.now().toString();
        long todayCount = all.stream()
                .filter(p -> p.getPrescribedAt() != null && p.getPrescribedAt().startsWith(today))
                .count();

        model.addAttribute("prescriptions", all);
        model.addAttribute("totalPrescriptions", all.size());
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("cancelledCount", cancelledCount);
        model.addAttribute("todayCount", todayCount);
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("doctors", doctorRepository.findAll());

        return "prescription-view";
    }

    // ══════════════════════════════════════════════
    // ── VIEW: Đơn thuốc của bệnh nhân (patient) ──
    // ══════════════════════════════════════════════
    @GetMapping("/my-prescriptions")
    public String showMyPrescriptions() {
        return "my-prescriptions-view";
    }

    // ══════════════════════════════════════════════
    // ── API: Tạo đơn thuốc mới ──
    // ══════════════════════════════════════════════
    @PostMapping("/prescriptions")
    @ResponseBody
    public ResponseEntity<?> createPrescription(@RequestBody Map<String, Object> body) {
        try {
            Long patientId = Long.valueOf(body.get("patientId").toString());
            Long doctorId  = Long.valueOf(body.get("doctorId").toString());

            Patient patient = patientRepository.findById(patientId).orElseThrow();
            Doctor  doctor  = doctorRepository.findById(doctorId).orElseThrow();

            Prescription rx = new Prescription();
            rx.setPatient(patient);
            rx.setDoctor(doctor);
            rx.setPrescribedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            rx.setDiagnosis(getStr(body, "diagnosis"));
            rx.setGeneralNote(getStr(body, "generalNote"));
            rx.setStatus("ACTIVE");

            // Gắn appointment nếu có
            if (body.get("appointmentId") != null && !body.get("appointmentId").toString().isEmpty()) {
                Long apptId = Long.valueOf(body.get("appointmentId").toString());
                appointmentRepository.findById(apptId).ifPresent(rx::setAppointment);
            }

            // Medicines JSON
            Object meds = body.get("medicines");
            if (meds != null) {
                rx.setMedicines(objectMapper.writeValueAsString(meds));
            }

            Prescription saved = prescriptionRepository.save(rx);
            // Tạo mã đơn thuốc
            saved.setPrescriptionCode(Prescription.generateCode(saved.getId()));
            prescriptionRepository.save(saved);

            return ResponseEntity.ok(Map.of(
                    "id", saved.getId(),
                    "code", saved.getPrescriptionCode(),
                    "message", "Tạo đơn thuốc thành công"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════
    // ── API: Lấy chi tiết 1 đơn thuốc ──
    // ══════════════════════════════════════════════
    @GetMapping("/prescriptions/{id}/detail")
    @ResponseBody
    public ResponseEntity<?> getPrescriptionDetail(@PathVariable Long id) {
        Prescription rx = prescriptionRepository.findById(id).orElse(null);
        if (rx == null) return ResponseEntity.status(404).body("Không tìm thấy");
        return ResponseEntity.ok(buildDetail(rx));
    }

    // ══════════════════════════════════════════════
    // ── API: Cập nhật đơn thuốc ──
    // ══════════════════════════════════════════════
    @PutMapping("/prescriptions/{id}")
    @ResponseBody
    public ResponseEntity<?> updatePrescription(@PathVariable Long id,
                                                @RequestBody Map<String, Object> body) {
        try {
            Prescription rx = prescriptionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn thuốc"));

            if ("CANCELLED".equals(rx.getStatus())) {
                return ResponseEntity.badRequest().body("Không thể sửa đơn đã huỷ");
            }

            rx.setDiagnosis(getStr(body, "diagnosis"));
            rx.setGeneralNote(getStr(body, "generalNote"));

            Object meds = body.get("medicines");
            if (meds != null) {
                rx.setMedicines(objectMapper.writeValueAsString(meds));
            }

            prescriptionRepository.save(rx);
            return ResponseEntity.ok(Map.of("message", "Cập nhật thành công"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════
    // ── API: Huỷ đơn thuốc ──
    // ══════════════════════════════════════════════
    @PatchMapping("/prescriptions/{id}/cancel")
    @ResponseBody
    public ResponseEntity<?> cancelPrescription(@PathVariable Long id) {
        Prescription rx = prescriptionRepository.findById(id).orElse(null);
        if (rx == null) return ResponseEntity.status(404).body("Không tìm thấy");
        rx.setStatus("CANCELLED");
        prescriptionRepository.save(rx);
        return ResponseEntity.ok(Map.of("message", "Đã huỷ đơn thuốc"));
    }

    // ══════════════════════════════════════════════
    // ── API: Xoá đơn thuốc ──
    // ══════════════════════════════════════════════
    @DeleteMapping("/prescriptions/{id}")
    @ResponseBody
    public ResponseEntity<?> deletePrescription(@PathVariable Long id) {
        if (!prescriptionRepository.existsById(id))
            return ResponseEntity.status(404).body("Không tìm thấy");
        prescriptionRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Đã xoá đơn thuốc"));
    }

    // ══════════════════════════════════════════════
    // ── API: Lấy tất cả đơn thuốc (JSON) ──
    // ══════════════════════════════════════════════
    @GetMapping("/prescriptions/all-json")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getAllJson() {
        List<Prescription> all = prescriptionRepository.findAllOrderByPrescribedAtDesc();
        return ResponseEntity.ok(all.stream().map(this::buildSummary).collect(Collectors.toList()));
    }

    // ══════════════════════════════════════════════
    // ── API: Đơn thuốc theo bệnh nhân ──
    // ══════════════════════════════════════════════
    @GetMapping("/prescriptions/patient/{patientId}")
    @ResponseBody
    public ResponseEntity<?> getByPatient(@PathVariable Long patientId) {
        List<Prescription> list = prescriptionRepository.findByPatientIdOrderByPrescribedAtDesc(patientId);
        return ResponseEntity.ok(list.stream().map(this::buildDetail).collect(Collectors.toList()));
    }

    // ══════════════════════════════════════════════
    // ── API: Đơn thuốc theo lịch khám ──
    // ══════════════════════════════════════════════
    @GetMapping("/prescriptions/appointment/{appointmentId}")
    @ResponseBody
    public ResponseEntity<?> getByAppointment(@PathVariable Long appointmentId) {
        return prescriptionRepository.findByAppointmentId(appointmentId)
                .map(rx -> ResponseEntity.ok((Object) buildDetail(rx)))
                .orElse(ResponseEntity.ok(null));
    }

    // ══════════════════════════════════════════════
    // ── HELPERS ──
    // ══════════════════════════════════════════════
    private Map<String, Object> buildDetail(Prescription rx) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id",               rx.getId());
        map.put("prescriptionCode", rx.getPrescriptionCode());
        map.put("prescribedAt",     rx.getPrescribedAt());
        map.put("diagnosis",        rx.getDiagnosis());
        map.put("generalNote",      rx.getGeneralNote());
        map.put("medicines",        rx.getMedicines());
        map.put("status",           rx.getStatus());
        if (rx.getPatient() != null) {
            map.put("patientId",   rx.getPatient().getId());
            map.put("patientName", rx.getPatient().getFirstName() + " " + rx.getPatient().getLastName());
            map.put("patientPhone",rx.getPatient().getPhone());
        }
        if (rx.getDoctor() != null) {
            map.put("doctorId",   rx.getDoctor().getId());
            map.put("doctorName", rx.getDoctor().getName());
            map.put("department", rx.getDoctor().getDepartment());
        }
        if (rx.getAppointment() != null) {
            map.put("appointmentId",   rx.getAppointment().getId());
            map.put("appointmentDate", rx.getAppointment().getAppointmentDate());
        }
        return map;
    }

    private Map<String, Object> buildSummary(Prescription rx) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id",               rx.getId());
        map.put("prescriptionCode", rx.getPrescriptionCode());
        map.put("prescribedAt",     rx.getPrescribedAt() != null ? rx.getPrescribedAt().substring(0, 10) : "");
        map.put("status",           rx.getStatus());
        map.put("diagnosis",        rx.getDiagnosis());
        if (rx.getPatient() != null)
            map.put("patientName", rx.getPatient().getFirstName() + " " + rx.getPatient().getLastName());
        if (rx.getDoctor() != null) {
            map.put("doctorName", rx.getDoctor().getName());
            map.put("department", rx.getDoctor().getDepartment());
        }
        // Đếm số thuốc
        int medCount = 0;
        if (rx.getMedicines() != null) {
            try {
                Object parsed = objectMapper.readValue(rx.getMedicines(), Object.class);
                if (parsed instanceof List) medCount = ((List<?>) parsed).size();
            } catch (Exception ignored) {}
        }
        map.put("medicineCount", medCount);
        return map;
    }

    private String getStr(Map<String, Object> body, String key) {
        Object val = body.get(key);
        return val != null ? val.toString() : "";
    }
}