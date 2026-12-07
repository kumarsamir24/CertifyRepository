package com.MinorProject.certify.Controller;

import com.MinorProject.certify.Model.Candidate;
import com.MinorProject.certify.Model.CandidateCertificate;
import com.MinorProject.certify.Model.JobPost;
import com.MinorProject.certify.config.SessionKeys;
import com.MinorProject.certify.logic.CertificateVerifier;
import com.MinorProject.certify.logic.ScoreCalculator;
import com.MinorProject.certify.logic.ScoreResult;
import com.MinorProject.certify.service.CertifyService;
import com.MinorProject.certify.service.PortalContentService;
import com.MinorProject.certify.service.RankingService;
import com.MinorProject.certify.service.ResumeService;
import com.MinorProject.certify.service.ScoreService;
import com.MinorProject.certify.view.RankRow;
import com.MinorProject.certify.view.StepView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Pages for candidates: welcome/login, register, home, profile, score, certificates, resume, jobs.
 * Logged-in pages are protected by CandidateGuard (see config/WebConfig).
 */
@Controller
public class CertifyController {

    @Autowired
    private CertifyService service;
    @Autowired
    private ScoreService scoreService;
    @Autowired
    private RankingService rankingService;
    @Autowired
    private ResumeService resumeService;
    @Autowired
    private PortalContentService contentService;


    // ------------------------------------------------------------------ login / register

    @GetMapping({"/", "/loginRegistry"})
    public String runIndex(HttpSession session, Model m) {
        if (session.getAttribute(SessionKeys.CANDIDATE_ID) != null) {
            return "redirect:/home";
        }
        m.addAttribute("totalOpenings", service.totalOpenings());
        return "loginRegistry";
    }

    @GetMapping("/register")
    public String register(Model m) {
        fillRegisterLists(m);
        m.addAttribute("form", new Candidate());
        return "register";
    }

    @PostMapping("/registerUser")
    public String registerUser(Candidate candidate, HttpServletRequest request, Model m, RedirectAttributes flash) {
        try {
            Candidate saved = service.registerCandidate(candidate);
            logIn(request, saved);
            flash.addFlashAttribute("toast", "Welcome, " + saved.getFullName() + "! Your profile is saved.");
            return "redirect:/home";
        } catch (IllegalArgumentException e) {
            candidate.setPassword(null);                 // never send the password back to the page
            fillRegisterLists(m);
            m.addAttribute("form", candidate);
            m.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @PostMapping("/login")
    public String login(@RequestParam("email") String email, @RequestParam("password") String password,
                        HttpServletRequest request, Model m, RedirectAttributes flash) {
        Candidate candidate = service.login(email, password);
        if (candidate != null) {
            logIn(request, candidate);
            flash.addFlashAttribute("toast", "Welcome back, " + candidate.getFullName() + "!");
            return "redirect:/home";
        }
        m.addAttribute("error", "Invalid email or password. Please try again.");
        m.addAttribute("enteredEmail", email);
        m.addAttribute("totalOpenings", service.totalOpenings());
        return "loginRegistry";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes flash) {
        session.invalidate();
        return "redirect:/loginRegistry";
    }


    // ------------------------------------------------------------------ home, score, profile

    @GetMapping("/home")
    public String home(HttpSession session, Model m) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        ScoreResult score = scoreService.scoreFor(candidate);
        RankRow rank = rankingService.rowOf(candidate);
        List<CandidateCertificate> certificates = service.getCertificates(candidate.getId());

        boolean hasResume = candidate.getResumeFileName() != null;
        boolean hasCertificate = !certificates.isEmpty();
        List<StepView> steps = new ArrayList<>();
        steps.add(new StepView("Register", "Your basic details are saved.", true));
        steps.add(new StepView("Upload resume", hasResume ? "Resume received." : "Upload a PDF, DOCX or TXT file.", hasResume));
        steps.add(new StepView("Add certificates", hasCertificate ? certificates.size() + " added." : "Add your credential IDs.", hasCertificate));
        steps.add(new StepView("Get shortlisted", rank != null && rank.isShortlisted() ? "You are inside the shortlist." : "Improve your score to enter the shortlist.",
                rank != null && rank.isShortlisted()));

        m.addAttribute("candidate", candidate);
        m.addAttribute("score", score);
        m.addAttribute("rank", rank);
        m.addAttribute("applicants", rankingService.applicantsOf(candidate.getPosition()));
        m.addAttribute("steps", steps);
        m.addAttribute("events", contentService.upcomingEvents());
        m.addAttribute("newsItems", contentService.allNews());
        m.addAttribute("totalOpenings", service.totalOpenings());
        m.addAttribute("totalJobs", service.countJobs());
        return "home";
    }

    @GetMapping("/score")
    public String score(HttpSession session, Model m) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        m.addAttribute("candidate", candidate);
        m.addAttribute("score", scoreService.scoreFor(candidate));
        m.addAttribute("rank", rankingService.rowOf(candidate));
        m.addAttribute("applicants", rankingService.applicantsOf(candidate.getPosition()));
        m.addAttribute("ranking", rankingService.rank(candidate.getPosition()));
        return "score";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model m) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        m.addAttribute("candidate", candidate);
        m.addAttribute("score", scoreService.scoreFor(candidate));
        m.addAttribute("qualifications", ScoreCalculator.QUALIFICATION_POINTS.keySet());
        m.addAttribute("resumeSkillList", ScoreService.splitCsv(candidate.getResumeSkills()));
        m.addAttribute("skillsText", candidate.getSkills() == null ? "" : String.join(", ", candidate.getSkills()));
        m.addAttribute("certificates", service.getCertificates(candidate.getId()));
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(HttpSession session,
                                @RequestParam("qualification") String qualification,
                                @RequestParam("experience") int experience,
                                @RequestParam(value = "profileLink", defaultValue = "") String profileLink,
                                @RequestParam("skills") List<String> skills,
                                RedirectAttributes flash) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        try {
            service.updateProfile(candidate.getId(), qualification, experience, profileLink, skills);
            flash.addFlashAttribute("toast", "Profile updated.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("toastError", e.getMessage());
        }
        return "redirect:/profile";
    }


    // ------------------------------------------------------------------ certificates

    @GetMapping("/certificates")
    public String certificates(HttpSession session, Model m) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        m.addAttribute("candidate", candidate);
        m.addAttribute("certificates", service.getCertificates(candidate.getId()));
        m.addAttribute("thisYear", java.time.Year.now().getValue());
        return "certificates";
    }

    @PostMapping("/certificates/add")
    public String addCertificate(HttpSession session,
                                 @RequestParam("title") String title,
                                 @RequestParam("issuer") String issuer,
                                 @RequestParam("credentialId") String credentialId,
                                 @RequestParam("issueYear") int issueYear,
                                 RedirectAttributes flash) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        try {
            CandidateCertificate added = service.addCertificate(candidate.getId(), title, issuer, credentialId, issueYear);
            if (CertificateVerifier.VERIFIED.equals(added.getStatus())) {
                flash.addFlashAttribute("toast", "Certificate verified.");
            } else if (CertificateVerifier.PENDING.equals(added.getStatus())) {
                flash.addFlashAttribute("toast", "Certificate added. It is waiting for a manual check.");
            } else {
                flash.addFlashAttribute("toastError", "Certificate added, but the credential ID was not accepted.");
            }
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("toastError", e.getMessage());
        }
        return "redirect:/certificates";
    }

    @PostMapping("/certificates/remove/{id}")
    public String removeCertificate(HttpSession session, @PathVariable("id") int id, RedirectAttributes flash) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        service.removeCertificate(candidate.getId(), id);
        flash.addFlashAttribute("toast", "Certificate removed.");
        return "redirect:/certificates";
    }


    // ------------------------------------------------------------------ resume

    @PostMapping("/resume/upload")
    public String uploadResume(HttpSession session, @RequestParam("resume") MultipartFile file,
                               @RequestParam(value = "back", defaultValue = "profile") String back,
                               RedirectAttributes flash) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        try {
            resumeService.saveResume(candidate, file);
            if (Boolean.TRUE.equals(candidate.getResumeReadable())) {
                flash.addFlashAttribute("toast", "Resume uploaded and read.");
            } else {
                flash.addFlashAttribute("toast", "Resume uploaded. We could not read its text, so skills are not matched from it.");
            }
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("toastError", e.getMessage());
        } catch (java.io.IOException e) {
            flash.addFlashAttribute("toastError", "The file could not be saved. Please try again.");
        }
        return "home".equals(back) ? "redirect:/home" : "redirect:/profile";
    }

    @GetMapping("/resume/download")
    public ResponseEntity<Resource> downloadResume(HttpSession session) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return ResponseEntity.notFound().build();
        }
        Path file = resumeService.fileOf(candidate);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }
        return Downloads.send(file, candidate.getResumeOriginalName());
    }


    // ------------------------------------------------------------------ jobs

    // Open to everybody. Logged-in candidates also see an "Apply" button.
    @GetMapping("/allJobs")
    public String allJobs(Model m) {
        List<JobPost> jobs = service.getAllJobPosts();
        m.addAttribute("jobPosts", jobs);
        m.addAttribute("totalOpenings", service.totalOpenings());
        return "jobPosts";
    }

    @PostMapping("/apply/{id}")
    public String apply(HttpSession session, @PathVariable("id") int jobId, RedirectAttributes flash) {
        Candidate candidate = current(session);
        if (candidate == null) {
            return "redirect:/logout";
        }
        try {
            JobPost job = service.applyForJob(candidate.getId(), jobId);
            flash.addFlashAttribute("toast", "You applied for " + job.getPostName() + ".");
            return "redirect:/score";
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("toastError", e.getMessage());
            return "redirect:/allJobs";
        }
    }


    // ------------------------------------------------------------------ helpers

    /** The candidate who is logged in, or null. */
    private Candidate current(HttpSession session) {
        Object id = session.getAttribute(SessionKeys.CANDIDATE_ID);
        if (id instanceof Integer) {
            return service.getCandidate((Integer) id);
        }
        return null;
    }

    /** Puts the candidate in the session. A new session id protects against "session fixation". */
    private void logIn(HttpServletRequest request, Candidate candidate) {
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        request.getSession(true).setAttribute(SessionKeys.CANDIDATE_ID, candidate.getId());
    }

    private void fillRegisterLists(Model m) {
        m.addAttribute("jobs", service.getAllJobPosts());
        m.addAttribute("qualifications", ScoreCalculator.QUALIFICATION_POINTS.keySet());
    }
}
