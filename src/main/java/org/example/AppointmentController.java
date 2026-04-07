package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;

    // ── VIEW: Admin quản lý lịch khám ──
    @GetMapping("/admin-appointments")
    public String showAdminAppointments() {
        return "admin-appointments-view";
    }

    // ── VIEW: Trang đặt lịch (bệnh nhân) ──
    @GetMapping("/book-appointment")
    public String showBookingForm(Model model) {
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("doctors", doctorRepository.findAll());
        return "book-appointment-view";
    }

    // ── VIEW: Danh sách tất cả lịch hẹn ──
    @GetMapping("/appointments")
    public String showAllAppointments(Model model) {
        model.addAttribute("appointments", appointmentRepository.findAll());
        return "appointments-view";
    }

    // ── VIEW: Lịch hẹn của bác sĩ ──
    @GetMapping("/doctor-appointments")
    public String showDoctorAppointments(@RequestParam Long doctorId, Model model) {
        model.addAttribute("appointments", appointmentRepository.findByDoctorId(doctorId));
        model.addAttribute("doctor", doctorRepository.findById(doctorId).orElse(null));
        return "doctor-appointments-view";
    }

    // ── API: Bệnh nhân tạo lịch hẹn ──
    @PostMapping("/appointments")
    @ResponseBody
    public ResponseEntity<Appointment> createAppointment(@RequestBody Map<String, Object> body) {
        try {
            Long patientId = Long.valueOf(body.get("patientId").toString());
            Long doctorId  = Long.valueOf(body.get("doctorId").toString());

            Patient patient = patientRepository.findById(patientId).orElseThrow();
            Doctor  doctor  = doctorRepository.findById(doctorId).orElseThrow();

            Appointment appt = new Appointment();
            appt.setPatient(patient);
            appt.setDoctor(doctor);
            appt.setAppointmentDate(body.get("appointmentDate").toString());
            appt.setAppointmentTime(body.get("appointmentTime").toString());
            appt.setReason(body.getOrDefault("reason", "").toString());
            appt.setNotes(body.getOrDefault("notes", "").toString());
            appt.setStatus("Pending");

            return ResponseEntity.ok(appointmentRepository.save(appt));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    // ── API: Bác sĩ xác nhận ──
    @PatchMapping("/appointments/{id}/confirm")
    @ResponseBody
    public ResponseEntity<String> confirmAppointment(@PathVariable Long id) {
        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if (appt == null) return ResponseEntity.status(404).body("Appointment not found");
        if (!"Pending".equals(appt.getStatus())) return ResponseEntity.badRequest().body("Invalid status: appointment must be Pending");
        appt.setStatus("Confirmed");
        appointmentRepository.save(appt);
        return ResponseEntity.ok("Confirmed");
    }

    // ── API: Hoàn thành ──
    @PatchMapping("/appointments/{id}/complete")
    @ResponseBody
    public ResponseEntity<String> completeAppointment(@PathVariable Long id) {
        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if (appt == null) return ResponseEntity.status(404).body("Appointment not found");
        if (!"Confirmed".equals(appt.getStatus())) return ResponseEntity.badRequest().body("Appointment must be Confirmed before completing");
        appt.setStatus("Completed");
        appointmentRepository.save(appt);
        return ResponseEntity.ok("Completed");
    }

    // ── API: Huỷ lịch ──
    @PatchMapping("/appointments/{id}/cancel")
    @ResponseBody
    public ResponseEntity<String> cancelAppointment(@PathVariable Long id) {
        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if (appt == null) return ResponseEntity.status(404).body("Appointment not found");
        if ("Completed".equals(appt.getStatus())) return ResponseEntity.badRequest().body("Cannot cancel a completed appointment");
        appt.setStatus("Cancelled");
        appointmentRepository.save(appt);
        return ResponseEntity.ok("Cancelled");
    }

    // ── API: Lấy theo bệnh nhân ──
    @GetMapping("/appointments/patient/{patientId}")
    @ResponseBody
    public List<Appointment> getByPatient(@PathVariable Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    // ── API: Lấy theo bác sĩ ──
    @GetMapping("/appointments/doctor/{doctorId}")
    @ResponseBody
    public List<Appointment> getByDoctor(@PathVariable Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    // ── API: Lấy slot đã bị đặt ──
    @GetMapping("/appointments/booked-slots")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getBookedSlots(
            @RequestParam Long doctorId,
            @RequestParam String date) {
        try {
            Doctor doctor = doctorRepository.findById(doctorId).orElseThrow();

            List<String> bookedTimes =
                    appointmentRepository.findBookedTimesByDoctorAndDate(doctorId, date);

            int maxPerSlot = doctor.getMaxAppointmentsPerSlot() != null
                    ? doctor.getMaxAppointmentsPerSlot() : 1;

            Map<String, Long> countMap = bookedTimes.stream()
                    .collect(Collectors.groupingBy(t -> t, Collectors.counting()));

            List<String> fullSlots = countMap.entrySet().stream()
                    .filter(e -> e.getValue() >= maxPerSlot)
                    .map(Map.Entry::getKey)
                    .toList();

            return ResponseEntity.ok(Map.of(
                    "fullSlots", fullSlots,
                    "duration", doctor.getAppointmentDuration() != null
                            ? doctor.getAppointmentDuration() : 30,
                    "advanceBookingDays", doctor.getAdvanceBookingDays() != null
                            ? doctor.getAdvanceBookingDays() : 30
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    // ── API: Lấy bác sĩ theo khoa ──
    @GetMapping("/doctors/by-department")
    @ResponseBody
    public List<Doctor> getDoctorsByDepartment(
            @RequestParam(required = false) String department) {

        List<Doctor> all = doctorRepository.findAll();

        return all.stream()
                .filter(d -> Boolean.TRUE.equals(d.getShowOnBookingPage()))
                .filter(d -> department == null || department.isEmpty()
                        || department.equals(d.getDepartment()))
                .toList();
    }

    // ── API: Chi tiết lịch hẹn cho modal ──
    @GetMapping("/appointments/detail/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAppointmentDetail(@PathVariable Long id) {
        Appointment a = appointmentRepository.findById(id).orElse(null);
        if (a == null) return ResponseEntity.status(404).build();

        Map<String, Object> map = new java.util.HashMap<>();
        map.put("id", a.getId());
        map.put("status", a.getStatus());
        map.put("appointmentDate", a.getAppointmentDate());
        map.put("appointmentTime", a.getAppointmentTime());
        map.put("reason", a.getReason());
        map.put("notes", a.getNotes());
        if (a.getPatient() != null) {
            map.put("patientName",  a.getPatient().getFirstName() + " " + a.getPatient().getLastName());
            map.put("patientPhone", a.getPatient().getPhone());
            map.put("patientEmail", a.getPatient().getEmail());
            map.put("patientBlood", a.getPatient().getBloodGroup());
        }
        if (a.getDoctor() != null) {
            map.put("doctorName", a.getDoctor().getName());
            map.put("department", a.getDoctor().getDepartment());
        }
        return ResponseEntity.ok(map);
    }

    // ── API: Lấy tất cả lịch hẹn dạng JSON cho trang danh sách ──
    @GetMapping("/appointments/all-json")
    @ResponseBody
    public List<Map<String, Object>> getAllAppointmentsJson() {
        return appointmentRepository.findAll().stream().map(a -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", a.getId());
            map.put("appointmentDate", a.getAppointmentDate());
            map.put("appointmentTime", a.getAppointmentTime());
            map.put("status", a.getStatus());
            map.put("reason", a.getReason());
            map.put("notes", a.getNotes());
            map.put("appointmentType", a.getDoctor() != null
                    ? a.getDoctor().getAppointmentType() : "In-person");
            if (a.getPatient() != null) {
                map.put("patientName",  a.getPatient().getFirstName() + " " + a.getPatient().getLastName());
                map.put("patientPhone", a.getPatient().getPhone());
            }
            if (a.getDoctor() != null) {
                map.put("doctorName", a.getDoctor().getName());
                map.put("department", a.getDoctor().getDepartment());
            }
            return map;
        }).collect(Collectors.toList());
    }
}