package org.example;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SessionInterceptor implements HandlerInterceptor {

    // Các URL không cần đăng nhập
    private static final String[] PUBLIC_URLS = {
            "/login", "/signup", "/api/login", "/api/register",
            "/select-role", "/patient-info",
            "/css/", "/js/", "/images/", "/favicon.ico",
            // Public APIs
            "/doctors/by-department", "/appointments/booked-slots"
    };

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        String uri = request.getRequestURI();

        // Cho phép public URLs
        for (String pub : PUBLIC_URLS) {
            if (uri.startsWith(pub)) return true;
        }

        // Kiểm tra session
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            return true;
        }

        // Nếu là API request → trả 401
        if (uri.startsWith("/api/") || request.getHeader("Accept") != null
                && request.getHeader("Accept").contains("application/json")) {
            response.setStatus(401);
            response.getWriter().write("{\"error\":\"Chưa đăng nhập\"}");
            return false;
        }

        // Redirect về login
        response.sendRedirect("/login");
        return false;
    }
}