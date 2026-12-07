package com.MinorProject.certify.service;

import com.MinorProject.certify.Model.Candidate;
import com.MinorProject.certify.Model.CandidateCertificate;
import com.MinorProject.certify.Model.JobPost;
import com.MinorProject.certify.Repository.CandidateRepo;
import com.MinorProject.certify.Repository.CertificateRepo;
import com.MinorProject.certify.Repository.JobPostRepo;
import com.MinorProject.certify.logic.CertificateVerifier;
import com.MinorProject.certify.logic.VerificationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

/**
 * Main service: candidates, job posts and certificates.
 *
 * Validation problems are reported by throwing IllegalArgumentException with a message
 * that is safe to show to the user. The controllers catch it and show the message.
 */
@Service
public class CertifyService {
    @Autowired
    private CandidateRepo repo;
    @Autowired
    private JobPostRepo postRepo;
    @Autowired
    private CertificateRepo certificateRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;


    // =====================================================================
    //  CANDIDATES
    // =====================================================================

    /** Checks the registration form and saves a new candidate. Returns the saved candidate. */
    public Candidate registerCandidate(Candidate form) {
        String name = clean(form.getFullName());
        String email = clean(form.getEMail()).toLowerCase();
        String phone = clean(form.getNumber());
        String password = form.getPassword() == null ? "" : form.getPassword();
        String position = clean(form.getPosition());
        String qualification = clean(form.getQualification());
        String link = clean(form.getProfileLink());
        List<String> skills = cleanSkills(form.getSkills());

        if (name.isEmpty()) {
            throw new IllegalArgumentException("Enter your full name.");
        }
        if (!email.matches("^\\S+@\\S+\\.\\S+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (phone.replaceAll("\\D", "").length() < 10) {
            throw new IllegalArgumentException("Enter a phone number with at least 10 digits.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password needs at least 6 characters.");
        }
        if (repo.findByEmail(email) != null) {
            throw new IllegalArgumentException("This email is already registered. Please log in.");
        }
        if (postRepo.findByPostName(position).isEmpty()) {
            throw new IllegalArgumentException("Choose a position from the list.");
        }
        if (qualification.isEmpty()) {
            throw new IllegalArgumentException("Choose your highest qualification.");
        }
        if (!link.isEmpty() && !link.startsWith("http://") && !link.startsWith("https://")) {
            throw new IllegalArgumentException("The profile link must start with http:// or https://");
        }
        if (skills.isEmpty()) {
            throw new IllegalArgumentException("Pick or type at least one skill.");
        }

        // Copy only the fields we trust into a NEW object (the form may contain extra values).
        Candidate candidate = new Candidate();
        candidate.setId(repo.findMaxId() + 1);
        candidate.setFullName(name);
        candidate.setEMail(email);
        candidate.setNumber(phone);
        candidate.setPassword(passwordEncoder.encode(password));
        candidate.setPosition(position);
        candidate.setQualification(qualification);
        candidate.setExperience(Math.max(0, Math.min(form.getExperience(), 40)));
        candidate.setProfileLink(link.isEmpty() ? null : link);
        candidate.setSkills(skills);
        candidate.setCreatedAt(LocalDateTime.now());
        return repo.save(candidate);
    }

    /** Returns the candidate when email and password are right, otherwise null. */
    public Candidate login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        Candidate candidate = repo.findByEmail(email.trim());
        if (candidate == null || candidate.getPassword() == null) {
            return null;
        }
        String stored = candidate.getPassword();

        if (stored.startsWith("$2")) {                       // a BCrypt hash
            return passwordEncoder.matches(password, stored) ? candidate : null;
        }
        // Old account from before passwords were hashed: compare plain text once, then upgrade it.
        if (stored.equals(password)) {
            candidate.setPassword(passwordEncoder.encode(password));
            repo.save(candidate);
            return candidate;
        }
        return null;
    }

    /** Updates the details the candidate may change later (not email, not password). */
    public void updateProfile(int candidateId, String qualification, int experience,
                              String profileLink, List<String> skills) {
        Candidate candidate = getCandidate(candidateId);
        if (candidate == null) {
            throw new IllegalArgumentException("Candidate not found.");
        }
        String link = clean(profileLink);
        if (!link.isEmpty() && !link.startsWith("http://") && !link.startsWith("https://")) {
            throw new IllegalArgumentException("The profile link must start with http:// or https://");
        }
        List<String> cleaned = cleanSkills(skills);
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Keep at least one skill.");
        }
        if (!clean(qualification).isEmpty()) {
            candidate.setQualification(clean(qualification));
        }
        candidate.setExperience(Math.max(0, Math.min(experience, 40)));
        candidate.setProfileLink(link.isEmpty() ? null : link);
        candidate.setSkills(cleaned);
        repo.save(candidate);
    }

    /** The candidate with this id, or null. */
    public Candidate getCandidate(int id) {
        return repo.findById(id).orElse(null);
    }

    public List<Candidate> getAllCandidates() {
        return repo.findAll();
    }

    public long countCandidates() {
        return repo.count();
    }


    // =====================================================================
    //  JOB POSTS
    // =====================================================================

    public void addJobPost(JobPost jobPost) {
        String name = clean(jobPost.getPostName());
        List<String> skills = cleanSkills(jobPost.getSkills());

        if (name.isEmpty()) {
            throw new IllegalArgumentException("Enter the job title.");
        }
        if (!postRepo.findByPostName(name).isEmpty()) {
            throw new IllegalArgumentException("A job with this title already exists.");
        }
        if (skills.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one required skill.");
        }
        JobPost post = new JobPost();
        post.setJobPostId(postRepo.findMaxId() + 1);
        post.setPostName(name);
        post.setPostDesc(clean(jobPost.getPostDesc()));
        post.setExperience(Math.max(0, jobPost.getExperience()));
        post.setOpenings(Math.max(1, jobPost.getOpenings()));
        post.setSkills(skills);
        postRepo.save(post);
    }

    public List<JobPost> getAllJobPosts() {
        return postRepo.findAll(Sort.by("jobPostId"));
    }

    public JobPost getJobPost(int id) {
        return postRepo.findById(id).orElse(null);
    }

    public void deleteJobPost(int id) {
        postRepo.deleteById(id);
    }

    public int totalOpenings() {
        int total = 0;
        for (JobPost job : postRepo.findAll()) {
            total = total + job.getOpenings();
        }
        return total;
    }

    public long countJobs() {
        return postRepo.count();
    }

    /** The candidate applies for a job: the job becomes the candidate's position. */
    public JobPost applyForJob(int candidateId, int jobId) {
        Candidate candidate = getCandidate(candidateId);
        JobPost job = getJobPost(jobId);
        if (candidate == null || job == null) {
            throw new IllegalArgumentException("This job is not available any more.");
        }
        candidate.setPosition(job.getPostName());
        repo.save(candidate);
        return job;
    }


    // =====================================================================
    //  CERTIFICATES
    // =====================================================================

    public List<CandidateCertificate> getCertificates(int candidateId) {
        return certificateRepo.findByCandidateId(candidateId);
    }

    /** Adds a certificate and checks it straight away (see logic/CertificateVerifier). */
    public CandidateCertificate addCertificate(int candidateId, String title, String issuer,
                                               String credentialId, int year) {
        title = clean(title);
        issuer = clean(issuer);
        credentialId = clean(credentialId).toUpperCase();

        if (title.isEmpty() || issuer.isEmpty() || credentialId.isEmpty()) {
            throw new IllegalArgumentException("Fill in the title, issuer and credential ID.");
        }
        if (year < 1990 || year > Year.now().getValue() + 1) {
            throw new IllegalArgumentException("Enter a valid year.");
        }
        for (CandidateCertificate existing : certificateRepo.findByCandidateId(candidateId)) {
            if (existing.getCredentialId().equalsIgnoreCase(credentialId)) {
                throw new IllegalArgumentException("This credential ID is already added.");
            }
        }

        VerificationResult result = CertificateVerifier.verify(credentialId);

        CandidateCertificate certificate = new CandidateCertificate();
        certificate.setCandidateId(candidateId);
        certificate.setTitle(title);
        certificate.setIssuer(issuer);
        certificate.setCredentialId(credentialId);
        certificate.setIssueYear(year);
        certificate.setStatus(result.getStatus());
        certificate.setNote(result.getNote());
        return certificateRepo.save(certificate);
    }

    /** A candidate removes one of THEIR OWN certificates. */
    public void removeCertificate(int candidateId, int certificateId) {
        CandidateCertificate certificate = certificateRepo.findById(certificateId).orElse(null);
        if (certificate != null && certificate.getCandidateId() == candidateId) {
            certificateRepo.delete(certificate);
        }
    }

    /** Admin decision for a certificate: VERIFIED or REJECTED. Returns the candidate id (or -1). */
    public int setCertificateStatus(int certificateId, String status) {
        CandidateCertificate certificate = certificateRepo.findById(certificateId).orElse(null);
        if (certificate == null) {
            return -1;
        }
        if (CertificateVerifier.VERIFIED.equals(status)) {
            certificate.setStatus(CertificateVerifier.VERIFIED);
            certificate.setNote("Approved by the hiring team.");
        } else if (CertificateVerifier.REJECTED.equals(status)) {
            certificate.setStatus(CertificateVerifier.REJECTED);
            certificate.setNote("Rejected by the hiring team.");
        } else {
            throw new IllegalArgumentException("Unknown status.");
        }
        certificateRepo.save(certificate);
        return certificate.getCandidateId();
    }

    public long countPendingCertificates() {
        return certificateRepo.countByStatus(CertificateVerifier.PENDING);
    }


    // =====================================================================
    //  SMALL HELPERS
    // =====================================================================

    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }

    /** Trims every skill, removes empty and repeated ones, and limits the list. */
    private static List<String> cleanSkills(List<String> skills) {
        List<String> result = new ArrayList<>();
        if (skills == null) {
            return result;
        }
        for (String skill : skills) {
            String s = clean(skill);
            if (s.isEmpty() || s.length() > 40 || result.size() >= 20) {
                continue;
            }
            boolean repeated = false;
            for (String already : result) {
                if (already.equalsIgnoreCase(s)) {
                    repeated = true;
                }
            }
            if (!repeated) {
                result.add(s);
            }
        }
        return result;
    }
}
