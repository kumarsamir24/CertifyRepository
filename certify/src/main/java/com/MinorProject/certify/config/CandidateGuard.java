package com.MinorProject.certify.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Sends visitors who are not logged in as a candidate to the login page. */
public class CandidateGuard implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.CANDIDATE_ID) != null) {
            return true;
        }
        response.sendRedirect(request.getContextPath() + "/loginRegistry");
        return false;
    }
}
