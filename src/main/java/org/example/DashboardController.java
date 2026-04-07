package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class DashboardController {

    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;

    @GetMapping("/dashboard")
    public String showDashboard(@RequestParam(required = false) String from, Model model) {
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("fromAdmin", "admin".equals(from));
        return "dashboard-view";
    }

    @GetMapping("/add-patient")
    public String showAddPatientForm() {
        return "add-patient-view";
    }

    @GetMapping("/patient-detail")
    public String showPatientDetail(@RequestParam Long id, Model model) {
        Patient patient = patientRepository.findById(id).orElse(null);
        model.addAttribute("patient", patient);

        // ── FIX: Load lịch hẹn của bệnh nhân, sắp xếp mới nhất trước ──
        if (patient != null) {
            List<Appointment> appointments = appointmentRepository
                    .findByPatientId(id)
                    .stream()
                    .sorted((a, b) -> {
                        int cmp = b.getAppointmentDate().compareTo(a.getAppointmentDate());
                        return cmp != 0 ? cmp : b.getAppointmentTime().compareTo(a.getAppointmentTime());
                    })
                    .collect(Collectors.toList());
            model.addAttribute("appointments", appointments);
        }

        return "patient-detail-view";
    }

    @GetMapping("/doctors")
    public String showDoctorDashboard(Model model) {
        model.addAttribute("doctors", doctorRepository.findAll());
        return "dashboard-doctor-view";
    }

    @GetMapping("/add-doctor")
    public String showAddDoctorForm() {
        return "add-doctor-view";
    }

    @GetMapping("/doctor-detail")
    public String showDoctorDetail(@RequestParam Long id, Model model) {
        model.addAttribute("doctor", doctorRepository.findById(id).orElse(null));
        return "doctor-detail-view";
    }

    @GetMapping("/edit-doctor")
    public String showEditDoctorForm(@RequestParam Long id, Model model) {
        model.addAttribute("doctor", doctorRepository.findById(id).orElse(null));
        return "edit-doctor-view";
    }

    @GetMapping("/doctor-dashboard")
    public String showDoctorDashboard2(Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        model.addAttribute("totalPatients", patientRepository.count());
        model.addAttribute("totalAppointments", appointmentRepository.count());
        model.addAttribute("recentAppointments", appointmentRepository.findAll()
                .stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .limit(5)
                .collect(Collectors.toList()));
        model.addAttribute("pendingCount", appointmentRepository.findByStatus("Pending").size());
        model.addAttribute("cancelledCount", appointmentRepository.findByStatus("Cancelled").size());
        return "doctor-dashboard-view";
    }

    @GetMapping("/admin-dashboard")
    public String showAdminDashboard(Model model) {
        return "admin-dashboard-view";
    }

    @GetMapping("/today-appointments")
    public String showTodayAppointments(Model model) {
        String today = java.time.LocalDate.now().toString();
        List<Appointment> all = appointmentRepository.findByDate(today);

        model.addAttribute("appointments", all);
        model.addAttribute("today", today);
        model.addAttribute("totalToday",     all.size());
        model.addAttribute("pendingCount",   all.stream().filter(a -> "Pending".equals(a.getStatus())).count());
        model.addAttribute("confirmedCount", all.stream().filter(a -> "Confirmed".equals(a.getStatus())).count());
        model.addAttribute("completedCount", all.stream().filter(a -> "Completed".equals(a.getStatus())).count());
        return "today-appointments-view";
    }
    @GetMapping("/patients/{id}")
    @ResponseBody
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id) {
        return patientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).build());
    }

    // ── API: Cập nhật thông tin bệnh nhân ────────────────────────────────
    @PutMapping("/patients/{id}")
    @ResponseBody
    public ResponseEntity<?> updatePatient(@PathVariable Long id,
                                           @RequestBody Patient incoming) {
        try {
            Patient existing = patientRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Bệnh nhân không tồn tại"));

            // Cập nhật các trường cho phép sửa
            existing.setFirstName(incoming.getFirstName());
            existing.setLastName(incoming.getLastName());
            existing.setDob(incoming.getDob());
            existing.setGender(incoming.getGender());
            existing.setBloodGroup(incoming.getBloodGroup());
            existing.setPhone(incoming.getPhone());
            existing.setEmail(incoming.getEmail());
            existing.setPrimaryDoctor(incoming.getPrimaryDoctor());
            existing.setStatus(incoming.getStatus());
            existing.setAddress1(incoming.getAddress1());
            existing.setAddress2(incoming.getAddress2());
            existing.setCity(incoming.getCity());
            existing.setState(incoming.getState());
            existing.setCountry(incoming.getCountry());
            existing.setPincode(incoming.getPincode());
            // lastAppointment KHÔNG cập nhật ở đây – tự động cập nhật khi khám xong

            return ResponseEntity.ok(patientRepository.save(existing));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi server: " + e.getMessage());
        }
    }

    // ── API: Xoá bệnh nhân ───────────────────────────────────────────────
    @DeleteMapping("/patients/{id}")
    @ResponseBody
    public ResponseEntity<String> deletePatient(@PathVariable Long id) {
        try {
            if (!patientRepository.existsById(id)) {
                return ResponseEntity.status(404).body("Bệnh nhân không tồn tại");
            }

            // Xoá các lịch hẹn liên quan trước (tránh lỗi foreign key)
            List<Appointment> appts = appointmentRepository.findByPatientId(id);
            appointmentRepository.deleteAll(appts);

            patientRepository.deleteById(id);
            return ResponseEntity.ok("Đã xoá bệnh nhân #" + id);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi khi xoá: " + e.getMessage());
        }
    }

    @PostMapping("/patients")
    @ResponseBody
    public ResponseEntity<Patient> addPatient(@RequestBody Patient patient) {
        try {
            return ResponseEntity.ok(patientRepository.save(patient));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/doctors")
    @ResponseBody
    public ResponseEntity<Doctor> addDoctor(@RequestBody Doctor doctor) {
        try {
            return ResponseEntity.ok(doctorRepository.save(doctor));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PutMapping("/doctors/{id}")
    @ResponseBody
    public ResponseEntity<Doctor> updateDoctor(@PathVariable Long id, @RequestBody Doctor doctor) {
        try {
            doctor.setId(id);
            return ResponseEntity.ok(doctorRepository.save(doctor));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
    @DeleteMapping("/doctors/{id}")
    @ResponseBody
    public ResponseEntity<String> deleteDoctor(@PathVariable Long id) {
        try {
            if (!doctorRepository.existsById(id))
                return ResponseEntity.status(404).body("Bác sĩ không tồn tại");
            doctorRepository.deleteById(id);
            return ResponseEntity.ok("Đã xoá bác sĩ #" + id);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi khi xoá: " + e.getMessage());
        }
    }

    // ── API: Lấy thông tin bệnh nhân cho patient-info form ──
    @GetMapping("/api/patient/{id}")
    @ResponseBody
    public ResponseEntity<Patient> getPatientByIdApi(@PathVariable Long id) {
        return patientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).build());
    }

}