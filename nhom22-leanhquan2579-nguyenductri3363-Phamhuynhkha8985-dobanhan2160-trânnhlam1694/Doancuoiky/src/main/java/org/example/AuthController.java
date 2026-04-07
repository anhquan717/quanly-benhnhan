package org.example;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ══════════════════════════════════════════════════
    //  PAGES
    // ══════════════════════════════════════════════════

    @GetMapping("/login")
    public String showLogin(HttpSession session) {
        // Nếu đã đăng nhập → redirect theo role
        if (session.getAttribute("userId") != null) {
            return redirectByRole((String) session.getAttribute("userRole"));
        }
        return "login";
    }

    @GetMapping("/signup")
    public String showSignup(HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return redirectByRole((String) session.getAttribute("userRole"));
        }
        return "signup";
    }

    @GetMapping("/select-role")
    public String showSelectRole() { return "select-role"; }

    @GetMapping("/patient-info")
    public String showPatientInfo() { return "patient-info"; }

    @GetMapping("/patient-dashboard")
    public String showPatientDashboard(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        if (!"PATIENT".equals(session.getAttribute("userRole"))) return "redirect:/login";
        model.addAttribute("currentUser", session.getAttribute("userName"));
        model.addAttribute("patientId",   session.getAttribute("patientId"));
        return "patient-dashboard";
    }

    @GetMapping("/chat")
    public String showChat(HttpSession session) {
        if (!isLoggedIn(session)) return "redirect:/login";
        return "chat-view";
    }

    // ══════════════════════════════════════════════════
    //  API: ĐĂNG NHẬP
    // ══════════════════════════════════════════════════

    @PostMapping("/api/login")
    @ResponseBody
    public ResponseEntity<?> login(@RequestBody Map<String, String> body,
                                   HttpSession session) {
        String email    = body.getOrDefault("email", "").trim().toLowerCase();
        String password = body.getOrDefault("password", "");

        if (email.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email và mật khẩu không được để trống"));
        }

        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Email không tồn tại"));
        }

        User user = opt.get();
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "Mật khẩu không đúng"));
        }

        // Lưu session
        session.setAttribute("userId",    user.getId());
        session.setAttribute("userEmail", user.getEmail());
        session.setAttribute("userName",  user.getFullName());
        session.setAttribute("userRole",  user.getRole());
        session.setAttribute("patientId", user.getPatientId());
        session.setAttribute("doctorId",  user.getDoctorId());
        session.setMaxInactiveInterval(60 * 60 * 8); // 8 tiếng

        // Trả về redirect URL theo role
        String redirectUrl = getRedirectUrl(user.getRole());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "role",    user.getRole(),
                "name",    user.getFullName() != null ? user.getFullName() : email,
                "redirect", redirectUrl
        ));
    }

    // ══════════════════════════════════════════════════
    //  API: ĐĂNG KÝ
    // ══════════════════════════════════════════════════

    @PostMapping("/api/register")
    @ResponseBody
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email    = body.getOrDefault("email", "").trim().toLowerCase();
        String password = body.getOrDefault("password", "");
        String role     = body.getOrDefault("role", "PATIENT").toUpperCase();
        String fullName = body.getOrDefault("fullName", "");

        // Validate
        if (email.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng nhập đầy đủ thông tin"));
        }
        if (password.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "Mật khẩu phải có ít nhất 6 ký tự"));
        }
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email này đã được đăng ký"));
        }
        if (!role.matches("PATIENT|DOCTOR|ADMIN")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Role không hợp lệ"));
        }

        // Tạo User
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setFullName(fullName.isEmpty() ? email : fullName);

        // Nếu là PATIENT → tự động tạo bản ghi Patient
        if ("PATIENT".equals(role)) {
            Patient patient = new Patient();
            String[] nameParts = fullName.trim().split(" ", 2);
            patient.setFirstName(nameParts[0]);
            patient.setLastName(nameParts.length > 1 ? nameParts[1] : "");
            patient.setEmail(email);
            patient.setStatus("Active");
            Patient saved = patientRepository.save(patient);
            user.setPatientId(saved.getId());
        }

        userRepository.save(user);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Đăng ký thành công! Vui lòng đăng nhập."
        ));
    }

    // ══════════════════════════════════════════════════
    //  API: ĐĂNG XUẤT
    // ══════════════════════════════════════════════════

    @PostMapping("/api/logout")
    @ResponseBody
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("redirect", "/login"));
    }

    @GetMapping("/logout")
    public String logoutGet(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ══════════════════════════════════════════════════
    //  API: THÔNG TIN USER HIỆN TẠI (cho JS)
    // ══════════════════════════════════════════════════

    @GetMapping("/api/me")
    @ResponseBody
    public ResponseEntity<?> getCurrentUser(HttpSession session) {
        if (!isLoggedIn(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
        }
        return ResponseEntity.ok(Map.of(
                "userId",    session.getAttribute("userId"),
                "email",     session.getAttribute("userEmail"),
                "name",      session.getAttribute("userName"),
                "role",      session.getAttribute("userRole"),
                "patientId", session.getAttribute("patientId") != null ? session.getAttribute("patientId") : "",
                "doctorId",  session.getAttribute("doctorId")  != null ? session.getAttribute("doctorId")  : ""
        ));
    }

    // ══════════════════════════════════════════════════
    //  HELPER
    // ══════════════════════════════════════════════════


    @GetMapping("/patient/profile")
    public String showPatientProfile(HttpSession session, Model model) {
        if (!isLoggedIn(session)) return "redirect:/login";
        if (!"PATIENT".equals(session.getAttribute("userRole"))) return "redirect:/login";

        Long patientId = (Long) session.getAttribute("patientId");

        // Nếu chưa có patientId hoặc thông tin chưa đầy đủ → redirect patient-info
        if (patientId == null) return "redirect:/patient-info";

        Patient patient = patientRepository.findById(patientId).orElse(null);
        if (patient == null) return "redirect:/patient-info";

        // Kiểm tra thông tin cơ bản đã điền chưa
        boolean hasBasicInfo = patient.getPhone() != null && !patient.getPhone().isEmpty()
                && patient.getDob()   != null && !patient.getDob().isEmpty()
                && patient.getGender() != null && !patient.getGender().isEmpty();

        if (!hasBasicInfo) return "redirect:/patient-info";

        model.addAttribute("patient",     patient);
        model.addAttribute("patientName", session.getAttribute("userName"));
        return "patient-profile-view";
    }

    @GetMapping("/admin-services")
    public String showAdminServices(HttpSession session) {
        if (!isLoggedIn(session)) return "redirect:/login";
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "redirect:/login";
        return "admin-services-view";
    }

    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("userId") != null;
    }

    private String getRedirectUrl(String role) {
        return switch (role) {
            case "DOCTOR" -> "/doctor-dashboard";
            case "ADMIN"  -> "/admin-dashboard";
            default       -> "/patient-dashboard";
        };
    }

    private String redirectByRole(String role) {
        if (role == null) return "redirect:/login";
        return "redirect:" + getRedirectUrl(role);
    }
}