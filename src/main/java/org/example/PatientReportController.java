package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class PatientReportController {

    @Autowired private PatientRepository patientRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private DoctorRepository doctorRepository;

    // ── GET: Trang báo cáo bệnh nhân ──
    @GetMapping("/patient-report")
    public String showPatientReport(Model model) {
        String thisMonth = LocalDate.now().toString().substring(0, 7); // yyyy-MM
        String lastMonth = LocalDate.now().minusMonths(1).toString().substring(0, 7);

        List<Patient>     patients     = patientRepository.findAll();
        List<Appointment> appointments = appointmentRepository.findAll();

        // ── Thống kê tổng ──
        long totalPatients     = patients.size();
        long totalAppointments = appointments.size();

        // Bệnh nhân có lần khám cuối trong tháng này
        long newThisMonth = patients.stream()
                .filter(p -> p.getLastAppointment() != null
                        && p.getLastAppointment().startsWith(thisMonth))
                .count();
        long newLastMonth = patients.stream()
                .filter(p -> p.getLastAppointment() != null
                        && p.getLastAppointment().startsWith(lastMonth))
                .count();

        // Bệnh nhân tái khám
        long followUpCount = appointments.stream()
                .filter(a -> "Follow-up".equals(a.getAppointmentCategory()))
                .map(a -> a.getPatient() != null ? a.getPatient().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        // Lịch hẹn tháng này
        long apptThisMonth = appointments.stream()
                .filter(a -> a.getAppointmentDate() != null
                        && a.getAppointmentDate().startsWith(thisMonth))
                .count();
        long apptLastMonth = appointments.stream()
                .filter(a -> a.getAppointmentDate() != null
                        && a.getAppointmentDate().startsWith(lastMonth))
                .count();

        model.addAttribute("totalPatients",     totalPatients);
        model.addAttribute("newThisMonth",       newThisMonth);
        model.addAttribute("totalAppointments",  totalAppointments);
        model.addAttribute("followUpCount",      followUpCount);
        model.addAttribute("apptThisMonth",      apptThisMonth);
        model.addAttribute("newLastMonth",       newLastMonth);
        model.addAttribute("apptLastMonth",      apptLastMonth);
        model.addAttribute("doctors",            doctorRepository.findAll());

        return "patient-report-view";
    }

    // ── GET: API trả JSON cho JS filter ──
    @GetMapping("/patient-report/data")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getReportData(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo,
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) String doctorId,
            @RequestParam(required = false) String status) {

        // Lấy tất cả lịch hẹn mới nhất theo từng bệnh nhân
        List<Patient> patients = patientRepository.findAll();
        List<Appointment> allAppointments = appointmentRepository.findAll();

        // Map: patientId → latest appointment
        Map<Long, Appointment> latestAppt = new HashMap<>();
        for (Appointment a : allAppointments) {
            if (a.getPatient() == null) continue;
            Long pid = a.getPatient().getId();
            Appointment existing = latestAppt.get(pid);
            if (existing == null
                    || a.getAppointmentDate().compareTo(existing.getAppointmentDate()) > 0) {
                latestAppt.put(pid, a);
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();

        for (Patient p : patients) {
            Appointment appt = latestAppt.get(p.getId());

            // ── Lọc theo patientId ──
            if (patientId != null && !patientId.isEmpty()) {
                if (!p.getId().toString().equals(patientId)) continue;
            }

            // ── Lọc theo doctorId ──
            if (doctorId != null && !doctorId.isEmpty()) {
                if (appt == null || appt.getDoctor() == null
                        || !appt.getDoctor().getId().toString().equals(doctorId)) continue;
            }

            // ── Lọc theo status ──
            if (status != null && !status.isEmpty()) {
                if (appt == null || !status.equalsIgnoreCase(appt.getStatus())) continue;
            }

            // ── Lọc theo date range ──
            if (dateFrom != null && !dateFrom.isEmpty() && p.getLastAppointment() != null) {
                if (p.getLastAppointment().compareTo(dateFrom) < 0) continue;
            }
            if (dateTo != null && !dateTo.isEmpty() && p.getLastAppointment() != null) {
                if (p.getLastAppointment().compareTo(dateTo) > 0) continue;
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id",           p.getId());
            row.put("name",         p.getFirstName() + " " + p.getLastName());
            row.put("age",          p.getAge());
            row.put("gender",       p.getGender() != null ? p.getGender() : "N/A");
            row.put("phone",        p.getPhone() != null ? p.getPhone() : "N/A");
            row.put("email",        p.getEmail() != null ? p.getEmail() : "");
            row.put("address",      buildAddress(p));
            row.put("lastAppt",     p.getLastAppointment() != null ? p.getLastAppointment() : "Chưa khám");
            row.put("status",       p.getStatus() != null ? p.getStatus() : "Active");
            row.put("apptStatus",   appt != null ? appt.getStatus() : "");
            row.put("doctorName",   appt != null && appt.getDoctor() != null
                    ? appt.getDoctor().getName() : "—");
            row.put("department",   appt != null && appt.getDoctor() != null
                    ? appt.getDoctor().getDepartment() : "");
            row.put("category",     appt != null ? appt.getAppointmentCategory() : "Normal");
            rows.add(row);
        }

        return ResponseEntity.ok(rows);
    }

    private String buildAddress(Patient p) {
        List<String> parts = new ArrayList<>();
        if (p.getCity()    != null && !p.getCity().isEmpty())    parts.add(p.getCity());
        if (p.getCountry() != null && !p.getCountry().isEmpty()) parts.add(p.getCountry());
        return parts.isEmpty() ? "N/A" : String.join(", ", parts);
    }
}