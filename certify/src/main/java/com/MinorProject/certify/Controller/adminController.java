package com.MinorProject.certify.Controller;

import com.MinorProject.certify.Model.Candidate;
import com.MinorProject.certify.Model.JobPost;
import com.MinorProject.certify.config.SessionKeys;
import com.MinorProject.certify.logic.ScoreResult;
import com.MinorProject.certify.service.CertifyService;
import com.MinorProject.certify.service.PortalContentService;
import com.MinorProject.certify.service.RankingService;
import com.MinorProject.certify.service.ResumeService;
import com.MinorProject.certify.service.ScoreService;
import com.MinorProject.certify.view.RankRow;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.List;

/**
 * Pages for the hiring team. Everything except the login page ("/admin") is protected by AdminGuard.
 *
 * The admin user name and password are read from application.properties (certify.admin.*).
 * FUTURE: keep admin accounts in the database with hashed passwords, or use Spring Security.
 */
@Controller
public class adminController {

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

    @Value("${certify.admin.username:admin}")
    private String adminUser;
    @Value("${certify.admin.password:admin123}")
    private String adminPassword;


    // ------------------------------------------------------------------ login

    @GetMapping("/admin")
    public String home(HttpSession session) {
        if (Boolean.TRUE.equals(session.getAttribute(SessionKeys.ADMIN))) {
            return "redirect:/adminHome";
        }
        return "adminLogin";
    }

    @PostMapping("/loginadmin")
    public String login(@RequestParam("username") String username, @RequestParam("password") String password,
                        HttpServletRequest request, Model m, RedirectAttributes flash) {
        if (same(username, adminUser) & same(password, adminPassword)) {
            HttpSession old = request.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            request.getSession(true).setAttribute(SessionKeys.ADMIN, true);
            flash.addFlashAttribute("toast", "Signed in as admin.");
            return "redirect:/adminHome";
        }
        m.addAttribute("error", "Wrong admin user name or password.");
        return "adminLogin";
    }

    @GetMapping("/adminLogout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin";
    }


    // ------------------------------------------------------------------ dashboard

    @GetMapping("/adminHome")
    public String dashboard(Model m) {
        m.addAttribute("candidateCount", service.countCandidates());
        m.addAttribute("jobCount", service.countJobs());
        m.addAttribute("openings", service.totalOpenings());
        m.addAttribute("pendingCertificates", service.countPendingCertificates());
        m.addAttribute("eventCount", contentService.countEvents());
        List<RankRow> ranking = rankingService.rank(null);
        int shortlisted = 0;
        for (RankRow row : ranking) {
            if (row.isShortlisted()) {
                shortlisted++;
            }
        }
        m.addAttribute("shortlistedCount", shortlisted);
        m.addAttribute("topRows", ranking.size() > 6 ? ranking.subList(0, 6) : ranking);
        return "adminHome";
    }


    // ------------------------------------------------------------------ jobs

    @GetMapping("/addjob")
    public String addJobs(Model m) {
        m.addAttribute("form", new JobPost());
        return "addJob";
    }

    @PostMapping("/handleform")
    public String handleForm(JobPost jobPost, Model m, RedirectAttributes flash) {
        try {
            service.addJobPost(jobPost);
            flash.addFlashAttribute("toast", "Job published.");
            return "redirect:/adminJobs";
        } catch (IllegalArgumentException e) {
            m.addAttribute("form", jobPost);
            m.addAttribute("error", e.getMessage());
            return "addJob";
        }
    }

    @GetMapping("/adminJobs")
    public String adminJobs(Model m) {
        m.addAttribute("jobPosts", service.getAllJobPosts());
        m.addAttribute("totalOpenings", service.totalOpenings());
        return "adminJobs";
    }

    @PostMapping("/admin/jobs/delete/{id}")
    public String deleteJob(@PathVariable("id") int id, RedirectAttributes flash) {
        service.deleteJobPost(id);
        flash.addFlashAttribute("toast", "Job deleted.");
        return "redirect:/adminJobs";
    }


    // ------------------------------------------------------------------ candidates

    @GetMapping("/allCandidates")
    public String getAllCandidates(Model m) {
        m.addAttribute("candidates", rankingService.candidateRows());
        return "Candidates";
    }

    @GetMapping("/admin/candidates/{id}")
    public String candidate(@PathVariable("id") int id, Model m, RedirectAttributes flash) {
        Candidate candidate = service.getCandidate(id);
        if (candidate == null) {
            flash.addFlashAttribute("toastError", "Candidate not found.");
            return "redirect:/allCandidates";
        }
        ScoreResult score = scoreService.scoreFor(candidate);
        m.addAttribute("candidate", candidate);
        m.addAttribute("score", score);
        m.addAttribute("certificates", service.getCertificates(id));
        m.addAttribute("rank", rankingService.rowOf(candidate));
        m.addAttribute("resumeSkillList", ScoreService.splitCsv(candidate.getResumeSkills()));
        return "candidateDetail";
    }

    @PostMapping("/admin/certificates/{id}/status")
    public String certificateStatus(@PathVariable("id") int id, @RequestParam("status") String status,
                                    RedirectAttributes flash) {
        try {
            int candidateId = service.setCertificateStatus(id, status);
            if (candidateId < 0) {
                flash.addFlashAttribute("toastError", "Certificate not found.");
                return "redirect:/allCandidates";
            }
            flash.addFlashAttribute("toast", "Certificate updated.");
            return "redirect:/admin/candidates/" + candidateId;
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("toastError", e.getMessage());
            return "redirect:/allCandidates";
        }
    }

    @GetMapping("/admin/candidates/{id}/resume")
    public ResponseEntity<Resource> resume(@PathVariable("id") int id) {
        Candidate candidate = service.getCandidate(id);
        Path file = candidate == null ? null : resumeService.fileOf(candidate);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }
        return Downloads.send(file, candidate.getResumeOriginalName());
    }


    // ------------------------------------------------------------------ ranking

    @GetMapping("/ranking")
    public String ranking(@RequestParam(value = "position", required = false) String position, Model m) {
        m.addAttribute("rows", rankingService.rank(position));
        m.addAttribute("jobs", service.getAllJobPosts());
        m.addAttribute("selected", position == null ? "" : position);
        return "ranking";
    }


    // ------------------------------------------------------------------ events and news

    @GetMapping("/adminContent")
    public String content(Model m) {
        m.addAttribute("events", contentService.allEvents());
        m.addAttribute("newsItems", contentService.allNews());
        return "adminContent";
    }

    @PostMapping("/admin/events/add")
    public String addEvent(@RequestParam("title") String title, @RequestParam("mode") String mode,
                           @RequestParam("eventDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           @RequestParam(value = "eventTime", defaultValue = "") String time,
                           RedirectAttributes flash) {
        try {
            contentService.addEvent(title, mode, date, time);
            flash.addFlashAttribute("toast", "Event added.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("toastError", e.getMessage());
        }
        return "redirect:/adminContent";
    }

    @PostMapping("/admin/events/delete/{id}")
    public String deleteEvent(@PathVariable("id") int id, RedirectAttributes flash) {
        contentService.deleteEvent(id);
        flash.addFlashAttribute("toast", "Event deleted.");
        return "redirect:/adminContent";
    }

    @PostMapping("/admin/news/add")
    public String addNews(@RequestParam("tag") String tag, @RequestParam("title") String title,
                          @RequestParam("text") String text, RedirectAttributes flash) {
        try {
            contentService.addNews(tag, title, text);
            flash.addFlashAttribute("toast", "News published.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("toastError", e.getMessage());
        }
        return "redirect:/adminContent";
    }

    @PostMapping("/admin/news/delete/{id}")
    public String deleteNews(@PathVariable("id") int id, RedirectAttributes flash) {
        contentService.deleteNews(id);
        flash.addFlashAttribute("toast", "News deleted.");
        return "redirect:/adminContent";
    }


    // Compares two texts without stopping at the first difference (so timing does not leak the password).
    private static boolean same(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
