package org.example;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class UserManagementController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ── VIEW: Trang quản lý tài khoản ──
    @GetMapping("/admin-users")
    public String showAdminUsers(HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/admin-dashboard";
        return "admin-users-view";
    }

    // ── API: Lấy danh sách tất cả user ──
    @GetMapping("/api/admin/users")
    @ResponseBody
    public ResponseEntity<?> getAllUsers(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Không có quyền");

        List<User> users = userRepository.findAll();

        List<Map<String, Object>> result = users.stream().map(u -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id",        u.getId());
            map.put("fullName",  u.getFullName());
            map.put("email",     u.getEmail());
            map.put("role",      u.getRole());
            map.put("patientId", u.getPatientId());
            map.put("doctorId",  u.getDoctorId());
            map.put("createdAt", u.getCreatedAt());

            // Thông tin bổ sung theo role
            if ("PATIENT".equals(u.getRole()) && u.getPatientId() != null) {
                patientRepository.findById(u.getPatientId()).ifPresent(p -> {
                    map.put("phone",  p.getPhone());
                    map.put("gender", p.getGender());
                    map.put("status", p.getStatus());
                });
            } else if ("DOCTOR".equals(u.getRole()) && u.getDoctorId() != null) {
                doctorRepository.findById(u.getDoctorId()).ifPresent(d -> {
                    map.put("phone",      d.getPhone());
                    map.put("department", d.getDepartment());
                    map.put("status",     "Active");
                });
            } else {
                map.put("status", "Active");
            }

            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // ── API: Lấy chi tiết 1 user ──
    @GetMapping("/api/admin/users/{id}")
    @ResponseBody
    public ResponseEntity<?> getUserDetail(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Không có quyền");

        User u = userRepository.findById(id).orElse(null);
        if (u == null) return ResponseEntity.status(404).body("Không tìm thấy user");

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id",        u.getId());
        map.put("fullName",  u.getFullName());
        map.put("email",     u.getEmail());
        map.put("role",      u.getRole());
        map.put("patientId", u.getPatientId());
        map.put("doctorId",  u.getDoctorId());
        map.put("createdAt", u.getCreatedAt());

        if ("PATIENT".equals(u.getRole()) && u.getPatientId() != null) {
            patientRepository.findById(u.getPatientId()).ifPresent(p -> {
                map.put("phone",  p.getPhone());
                map.put("gender", p.getGender());
                map.put("dob",    p.getDob());
                map.put("status", p.getStatus());
            });
        } else if ("DOCTOR".equals(u.getRole()) && u.getDoctorId() != null) {
            doctorRepository.findById(u.getDoctorId()).ifPresent(d -> {
                map.put("phone",      d.getPhone());
                map.put("department", d.getDepartment());
                map.put("designation", d.getDesignation());
            });
        }

        return ResponseEntity.ok(map);
    }

    // ── API: Cập nhật thông tin user ──
    @PutMapping("/api/admin/users/{id}")
    @ResponseBody
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @RequestBody Map<String, Object> body,
                                        HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Không có quyền");

        User u = userRepository.findById(id).orElse(null);
        if (u == null) return ResponseEntity.status(404).body("Không tìm thấy user");

        // Cập nhật fullName
        if (body.containsKey("fullName")) {
            u.setFullName(body.get("fullName").toString());
        }

        // Cập nhật email (kiểm tra trùng)
        if (body.containsKey("email")) {
            String newEmail = body.get("email").toString().trim().toLowerCase();
            if (!newEmail.equals(u.getEmail())) {
                if (userRepository.existsByEmail(newEmail)) {
                    return ResponseEntity.badRequest().body("Email đã tồn tại");
                }
                u.setEmail(newEmail);
            }
        }

        // Đổi mật khẩu (nếu có)
        if (body.containsKey("newPassword")) {
            String newPass = body.get("newPassword").toString();
            if (newPass.length() >= 6) {
                u.setPassword(passwordEncoder.encode(newPass));
            } else if (!newPass.isEmpty()) {
                return ResponseEntity.badRequest().body("Mật khẩu phải có ít nhất 6 ký tự");
            }
        }

        userRepository.save(u);

        // Cập nhật thông tin Patient/Doctor liên kết
        if ("PATIENT".equals(u.getRole()) && u.getPatientId() != null) {
            patientRepository.findById(u.getPatientId()).ifPresent(p -> {
                if (body.containsKey("phone"))  p.setPhone(body.get("phone").toString());
                if (body.containsKey("status")) p.setStatus(body.get("status").toString());
                // Sync tên
                String name = u.getFullName();
                String[] parts = name.trim().split(" ", 2);
                p.setFirstName(parts[0]);
                p.setLastName(parts.length > 1 ? parts[1] : "");
                patientRepository.save(p);
            });
        } else if ("DOCTOR".equals(u.getRole()) && u.getDoctorId() != null) {
            doctorRepository.findById(u.getDoctorId()).ifPresent(d -> {
                if (body.containsKey("phone"))      d.setPhone(body.get("phone").toString());
                if (body.containsKey("department")) d.setDepartment(body.get("department").toString());
                d.setName(u.getFullName());
                doctorRepository.save(d);
            });
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "Cập nhật thành công"));
    }

    // ── API: Xóa user ──
    @DeleteMapping("/api/admin/users/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteUser(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Không có quyền");

        // Không cho xóa chính mình
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId != null && currentUserId.equals(id)) {
            return ResponseEntity.badRequest().body("Không thể xóa tài khoản đang đăng nhập");
        }

        User u = userRepository.findById(id).orElse(null);
        if (u == null) return ResponseEntity.status(404).body("Không tìm thấy user");

        // Xóa dữ liệu liên quan
        if ("PATIENT".equals(u.getRole()) && u.getPatientId() != null) {
            // Xóa appointments trước
            List<Appointment> appts = appointmentRepository.findByPatientId(u.getPatientId());
            appointmentRepository.deleteAll(appts);
            patientRepository.deleteById(u.getPatientId());
        }
        // Với DOCTOR: không xóa doctor record để giữ lịch sử, chỉ xóa user account

        userRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Đã xóa tài khoản"));
    }

    // ── API: Thống kê nhanh ──
    @GetMapping("/api/admin/users/stats")
    @ResponseBody
    public ResponseEntity<?> getUserStats(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body("Không có quyền");

        List<User> all = userRepository.findAll();
        long total   = all.size();
        long patient = all.stream().filter(u -> "PATIENT".equals(u.getRole())).count();
        long doctor  = all.stream().filter(u -> "DOCTOR".equals(u.getRole())).count();
        long admin   = all.stream().filter(u -> "ADMIN".equals(u.getRole())).count();

        return ResponseEntity.ok(Map.of(
                "total",   total,
                "patient", patient,
                "doctor",  doctor,
                "admin",   admin
        ));
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }
}