package com.MinorProject.certify.config;

import com.MinorProject.certify.Model.Candidate;
import com.MinorProject.certify.service.CertifyService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Adds "who is logged in" to every page, so the navigation bar can show the right links. */
@ControllerAdvice
public class GlobalModelAdvice {

    @Autowired
    private CertifyService service;

    @ModelAttribute("loggedCandidate")
    public Candidate loggedCandidate(HttpSession session) {
        Object id = session.getAttribute(SessionKeys.CANDIDATE_ID);
        if (id instanceof Integer) {
            return service.getCandidate((Integer) id);
        }
        return null;
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute(SessionKeys.ADMIN));
    }
}
