package com.MinorProject.certify.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Only a logged-in admin may open the admin pages. Everybody else goes to the admin login. */
public class AdminGuard implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && Boolean.TRUE.equals(session.getAttribute(SessionKeys.ADMIN))) {
            return true;
        }
        response.sendRedirect(request.getContextPath() + "/admin");
        return false;
    }
}
