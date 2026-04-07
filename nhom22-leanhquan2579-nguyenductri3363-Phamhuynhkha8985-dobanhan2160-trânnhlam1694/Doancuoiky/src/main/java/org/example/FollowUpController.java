package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpSession;

@Controller
public class FollowUpController {

    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;

    // ── GET: Trang danh sách lịch tái khám ───────────────────────────────
    @GetMapping("/follow-up")
    public String showFollowUpPage(Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        List<Appointment> followUps = appointmentRepository.findAll()
                .stream()
                .filter(a -> "Follow-up".equals(a.getAppointmentCategory()))
                .sorted((a, b) -> {
                    int cmp = b.getAppointmentDate().compareTo(a.getAppointmentDate());
                    if (cmp != 0) return cmp;
                    return b.getAppointmentTime().compareTo(a.getAppointmentTime());
                })
                .collect(Collectors.toList());

        String today = java.time.LocalDate.now().toString();

        long todayCount     = followUps.stream().filter(a -> today.equals(a.getAppointmentDate())).count();
        long pendingCount   = followUps.stream().filter(a -> "Pending".equals(a.getStatus())).count();
        long confirmedCount = followUps.stream().filter(a -> "Confirmed".equals(a.getStatus())).count();
        long completedCount = followUps.stream().filter(a -> "Completed".equals(a.getStatus())).count();

        model.addAttribute("followUps",      followUps);
        model.addAttribute("patients",       patientRepository.findAll());
        model.addAttribute("doctors",        doctorRepository.findAll());
        model.addAttribute("totalFollowUps", followUps.size());
        model.addAttribute("todayCount",     todayCount);
        model.addAttribute("pendingCount",   pendingCount);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("completedCount", completedCount);

        return "follow-up-view";
    }

    // ── POST: Bác sĩ tạo lịch tái khám ──────────────────────────────────
    @PostMapping("/follow-ups")
    @ResponseBody
    public ResponseEntity<?> createFollowUp(@RequestBody Map<String, Object> body) {
        try {
            Long patientId = Long.valueOf(body.get("patientId").toString());
            Long doctorId  = Long.valueOf(body.get("doctorId").toString());

            Patient patient = patientRepository.findById(patientId).orElseThrow();
            Doctor  doctor  = doctorRepository.findById(doctorId).orElseThrow();

            Appointment fu = new Appointment();
            fu.setPatient(patient);
            fu.setDoctor(doctor);
            fu.setAppointmentDate(body.get("appointmentDate").toString());
            fu.setAppointmentTime(body.get("appointmentTime").toString());
            fu.setReason(body.getOrDefault("reason", "Tái khám").toString());
            fu.setNotes(body.getOrDefault("notes", "").toString());
            fu.setStatus("Pending");
            fu.setAppointmentCategory("Follow-up");

            Appointment saved = appointmentRepository.save(fu);
            return ResponseEntity.ok(Map.of("id", saved.getId(), "message", "Tạo lịch tái khám thành công"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi: " + e.getMessage());
        }
    }

    // ── PATCH: Cập nhật trạng thái ────────────────────────────────────────
    @PatchMapping("/follow-ups/{id}/status")
    @ResponseBody
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        Appointment fu = appointmentRepository.findById(id).orElse(null);
        if (fu == null) return ResponseEntity.status(404).body("Không tìm thấy");
        if (!"Follow-up".equals(fu.getAppointmentCategory()))
            return ResponseEntity.badRequest().body("Không phải lịch tái khám");
        fu.setStatus(body.get("status"));
        appointmentRepository.save(fu);
        return ResponseEntity.ok(Map.of("message", "Cập nhật thành công"));
    }

    // ── DELETE: Xoá ──────────────────────────────────────────────────────
    @DeleteMapping("/follow-ups/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteFollowUp(@PathVariable Long id) {
        Appointment fu = appointmentRepository.findById(id).orElse(null);
        if (fu == null) return ResponseEntity.status(404).body("Không tìm thấy");
        if (!"Follow-up".equals(fu.getAppointmentCategory()))
            return ResponseEntity.badRequest().body("Không phải lịch tái khám");
        appointmentRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Đã xoá"));
    }
    // ── GET: Trang lịch tái khám cá nhân (role=PATIENT) ──────────────────
    @GetMapping("/my-follow-ups")
    public String showMyFollowUps(HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        if (!"PATIENT".equals(session.getAttribute("userRole"))) return "redirect:/login";
        return "my-follow-up-view";
    }

    // ── API: Lấy danh sách tái khám theo patientId (cho JS fetch) ─────────
    @GetMapping("/my-follow-ups/data")
    @ResponseBody
    public ResponseEntity<?> getMyFollowUps(@RequestParam Long patientId,
                                            HttpSession session) {
        // Bảo vệ: bệnh nhân chỉ xem được lịch của chính mình
        String role = (String) session.getAttribute("userRole");
        if ("PATIENT".equals(role)) {
            Long sessionPatientId = (Long) session.getAttribute("patientId");
            if (sessionPatientId == null || !sessionPatientId.equals(patientId)) {
                return ResponseEntity.status(403).build();
            }
        }

        List<Appointment> followUps = appointmentRepository.findByPatientId(patientId)
                .stream()
                .filter(a -> "Follow-up".equals(a.getAppointmentCategory()))
                .sorted((a, b) -> {
                    int cmp = b.getAppointmentDate().compareTo(a.getAppointmentDate());
                    return cmp != 0 ? cmp : b.getAppointmentTime().compareTo(a.getAppointmentTime());
                })
                .collect(Collectors.toList());

        List<Map<String, Object>> result = followUps.stream().map(a -> {
            Map<String, Object> map = new java.util.LinkedHashMap<>();
            map.put("id",              a.getId());
            map.put("appointmentDate", a.getAppointmentDate());
            map.put("appointmentTime", a.getAppointmentTime());
            map.put("reason",          a.getReason());
            map.put("notes",           a.getNotes());
            map.put("status",          a.getStatus());
            map.put("doctorName",      a.getDoctor() != null ? a.getDoctor().getName() : null);
            map.put("department",      a.getDoctor() != null ? a.getDoctor().getDepartment() : null);
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}