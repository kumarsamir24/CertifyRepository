package com.MinorProject.certify.service;

import com.MinorProject.certify.Model.Candidate;
import com.MinorProject.certify.Model.CandidateCertificate;
import com.MinorProject.certify.Model.JobPost;
import com.MinorProject.certify.Repository.CandidateRepo;
import com.MinorProject.certify.Repository.CertificateRepo;
import com.MinorProject.certify.Repository.JobPostRepo;
import com.MinorProject.certify.logic.CertificateVerifier;
import com.MinorProject.certify.logic.ScoreResult;
import com.MinorProject.certify.view.CandidateRow;
import com.MinorProject.certify.view.RankRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ranks the candidates of every job by score and marks the shortlist.
 * Rule: the best candidates of a job are shortlisted, as many as the job has vacancies (openings).
 */
@Service
public class RankingService {

    @Autowired
    private CandidateRepo candidateRepo;
    @Autowired
    private JobPostRepo postRepo;
    @Autowired
    private CertificateRepo certificateRepo;
    @Autowired
    private ScoreService scoreService;

    /** Ranking table. "position" is a job name, or null/empty for all jobs. */
    public List<RankRow> rank(String position) {
        List<JobPost> jobs = postRepo.findAll(Sort.by("jobPostId"));
        List<Candidate> candidates = candidateRepo.findAll();
        Map<Integer, List<CandidateCertificate>> certificates = certificatesByCandidate();

        List<RankRow> rows = new ArrayList<>();
        for (JobPost job : jobs) {
            if (position != null && !position.isEmpty() && !position.equals(job.getPostName())) {
                continue;
            }
            // 1. score every candidate who applied for this job
            final Map<Integer, Integer> scores = new HashMap<>();
            List<Candidate> applicants = new ArrayList<>();
            for (Candidate c : candidates) {
                if (job.getPostName().equals(c.getPosition())) {
                    List<CandidateCertificate> own = certificates.get(c.getId());
                    if (own == null) {
                        own = new ArrayList<>();
                    }
                    ScoreResult result = scoreService.scoreFor(c, own, job.getSkills() == null ? new ArrayList<String>() : job.getSkills());
                    scores.put(c.getId(), result.getTotal());
                    applicants.add(c);
                }
            }
            // 2. highest score first (same score: alphabetical)
            Collections.sort(applicants, new Comparator<Candidate>() {
                @Override
                public int compare(Candidate a, Candidate b) {
                    int byScore = scores.get(b.getId()) - scores.get(a.getId());
                    if (byScore != 0) {
                        return byScore;
                    }
                    return a.getFullName().compareToIgnoreCase(b.getFullName());
                }
            });
            // 3. rank 1, 2, 3 ... and shortlist the first "openings" of them
            int seats = job.getOpenings();
            for (int i = 0; i < applicants.size(); i++) {
                Candidate c = applicants.get(i);
                int rank = i + 1;
                rows.add(new RankRow(rank, c.getId(), c.getFullName(), job.getPostName(),
                        scores.get(c.getId()), seats, rank <= seats, rank == seats));
            }
        }
        return rows;
    }

    /** The row of one candidate inside the ranking of their job, or null. */
    public RankRow rowOf(Candidate candidate) {
        for (RankRow row : rank(candidate.getPosition())) {
            if (row.getCandidateId() == candidate.getId()) {
                return row;
            }
        }
        return null;
    }

    /** Number of candidates who applied for a job. */
    public int applicantsOf(String position) {
        return rank(position).size();
    }

    /** All candidates with their score, for the admin table. */
    public List<CandidateRow> candidateRows() {
        Map<Integer, List<CandidateCertificate>> certificates = certificatesByCandidate();
        Map<String, List<String>> jobSkills = new HashMap<>();
        for (JobPost job : postRepo.findAll()) {
            jobSkills.put(job.getPostName(), job.getSkills() == null ? new ArrayList<String>() : job.getSkills());
        }

        List<CandidateRow> rows = new ArrayList<>();
        for (Candidate c : candidateRepo.findAll(Sort.by("id"))) {
            List<CandidateCertificate> own = certificates.get(c.getId());
            if (own == null) {
                own = new ArrayList<>();
            }
            List<String> needed = jobSkills.get(c.getPosition());
            if (needed == null) {
                needed = new ArrayList<>();
            }
            int verified = 0;
            int pending = 0;
            for (CandidateCertificate cert : own) {
                if (CertificateVerifier.VERIFIED.equals(cert.getStatus())) {
                    verified++;
                } else if (CertificateVerifier.PENDING.equals(cert.getStatus())) {
                    pending++;
                }
            }
            int score = scoreService.scoreFor(c, own, needed).getTotal();
            rows.add(new CandidateRow(c.getId(), c.getFullName(), c.getEMail(), c.getNumber(), c.getPosition(),
                    c.getQualification(), c.getExperience(),
                    c.getSkills() == null ? new ArrayList<String>() : c.getSkills(),
                    c.getProfileLink(), score, verified, pending, c.getResumeFileName() != null));
        }
        return rows;
    }

    // Groups all certificates by the candidate who owns them (one database query for everybody).
    private Map<Integer, List<CandidateCertificate>> certificatesByCandidate() {
        Map<Integer, List<CandidateCertificate>> map = new HashMap<>();
        for (CandidateCertificate certificate : certificateRepo.findAll()) {
            if (!map.containsKey(certificate.getCandidateId())) {
                map.put(certificate.getCandidateId(), new ArrayList<CandidateCertificate>());
            }
            map.get(certificate.getCandidateId()).add(certificate);
        }
        return map;
    }
}
