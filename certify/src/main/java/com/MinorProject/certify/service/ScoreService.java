package com.MinorProject.certify.service;

import com.MinorProject.certify.Model.Candidate;
import com.MinorProject.certify.Model.CandidateCertificate;
import com.MinorProject.certify.Model.JobPost;
import com.MinorProject.certify.Repository.CertificateRepo;
import com.MinorProject.certify.Repository.JobPostRepo;
import com.MinorProject.certify.logic.ScoreCalculator;
import com.MinorProject.certify.logic.ScoreResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects the data of a candidate from the database and gives it to ScoreCalculator.
 * The maths itself is in logic/ScoreCalculator.java.
 */
@Service
public class ScoreService {

    @Autowired
    private CertificateRepo certificateRepo;
    @Autowired
    private JobPostRepo postRepo;

    /** Score of one candidate (loads the certificates and the job by itself). */
    public ScoreResult scoreFor(Candidate candidate) {
        List<CandidateCertificate> certificates = certificateRepo.findByCandidateId(candidate.getId());
        return scoreFor(candidate, certificates, neededSkills(candidate.getPosition()));
    }

    /** Same, but the caller already has the certificates and the needed skills (faster for long lists). */
    public ScoreResult scoreFor(Candidate candidate, List<CandidateCertificate> certificates, List<String> neededSkills) {
        List<String> statuses = new ArrayList<>();
        for (CandidateCertificate certificate : certificates) {
            statuses.add(certificate.getStatus());
        }
        boolean hasResume = candidate.getResumeFileName() != null;
        boolean hasLink = candidate.getProfileLink() != null && !candidate.getProfileLink().isBlank();

        return ScoreCalculator.calculate(
                candidate.getQualification(),
                candidate.getExperience(),
                copyOf(candidate.getSkills()),
                neededSkills,
                hasResume,
                splitCsv(candidate.getResumeSkills()),
                hasLink,
                statuses);
    }

    /** The skills a job asks for. Empty list when the job does not exist (any more). */
    public List<String> neededSkills(String position) {
        if (position == null) {
            return new ArrayList<>();
        }
        List<JobPost> jobs = postRepo.findByPostName(position);
        if (jobs.isEmpty()) {
            return new ArrayList<>();
        }
        return copyOf(jobs.get(0).getSkills());
    }

    /** "Java,Spring Boot" -> ["Java", "Spring Boot"] */
    public static List<String> splitCsv(String text) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        for (String part : text.split(",")) {
            if (!part.isBlank()) {
                result.add(part.trim());
            }
        }
        return result;
    }

    private static List<String> copyOf(List<String> list) {
        return list == null ? new ArrayList<>() : new ArrayList<>(list);
    }
}
