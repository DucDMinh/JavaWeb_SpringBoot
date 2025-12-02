package com.haui.config;

import com.haui.model.User;
import com.haui.service.EmailService;
import com.haui.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component // *** QUAN TRỌNG: nếu thiếu -> handler không chạy ***
public class CustomSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    // ========================= REDIRECT THEO ROLE ============================
    protected String determineTargetUrl(Authentication authentication) {

        Map<String, String> roleTargetUrlMap = new HashMap<>();
        roleTargetUrlMap.put("ROLE_USER", "/home");
        roleTargetUrlMap.put("ROLE_ADMIN", "/admin");
        roleTargetUrlMap.put("ROLE_STAFF", "/admin");

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            if (roleTargetUrlMap.containsKey(role)) {
                return roleTargetUrlMap.get(role);
            }
        }

        return "/home";
    }

    // ========================= SET SESSION + CLEAR ERROR =====================
    protected void clearAuthenticationAttributes(HttpServletRequest request, Authentication authentication) {

        HttpSession session = request.getSession();
        if (session == null)
            return;

        session.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);

        String username = authentication.getName();
        User user = userService.getUserByUsername(username);

        if (user == null) {
            user = userService.getUserByEmail(username);
        }

        if (user != null) {
            session.setAttribute("id", user.getId());
            session.setAttribute("email", user.getEmail());
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("avatar", user.getAvatar());

            if (user.getRole() != null) {
                session.setAttribute("role", user.getRole().getName());
            } else {
                session.setAttribute("role", "USER");
            }

            emailService.sendLoginSuccessEmail(user.getEmail(), user.getFullName());
        }
    }

    // ========================= SAU KHI LOGIN THÀNH CÔNG =======================
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        System.out.println(">>>> CustomSuccessHandler chạy thành công!");

        clearAuthenticationAttributes(request, authentication);

        String targetUrl = determineTargetUrl(authentication);
        redirectStrategy.sendRedirect(request, response, targetUrl);
    }
}
