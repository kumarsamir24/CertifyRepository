package com.MinorProject.certify.config;

import com.MinorProject.certify.Model.*;
import com.MinorProject.certify.Repository.*;
import com.MinorProject.certify.logic.CertificateVerifier;
import com.MinorProject.certify.logic.VerificationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Fills EMPTY tables with sample data so the portal looks alive on the first run.
 * It never touches a table that already has rows.
 * Turn it off with   certify.seed-demo-data=false   in application.properties.
 *
 * DATABASE: when the company starts using real data, switch this off.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Value("${certify.seed-demo-data:true}")
    private boolean seed;

    @Autowired private JobPostRepo jobRepo;
    @Autowired private CandidateRepo candidateRepo;
    @Autowired private CertificateRepo certificateRepo;
    @Autowired private EventRepo eventRepo;
    @Autowired private NewsRepo newsRepo;
    @Autowired private PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (!seed) {
            return;
        }
        if (jobRepo.count() == 0) {
            seedJobs();
        }
        if (candidateRepo.count() == 0) {
            seedCandidates();
        }
        if (eventRepo.count() == 0) {
            seedEvents();
        }
        if (newsRepo.count() == 0) {
            seedNews();
        }
    }

    private void seedJobs() {
        addJob(1, "Java Backend Developer", "Build REST APIs with Spring Boot and MySQL.", 2, 4,
                "Java", "Spring Boot", "MySQL", "REST", "Git");
        addJob(2, "Frontend Developer", "Create fast, accessible web pages with modern JavaScript.", 1, 3,
                "JavaScript", "React", "HTML", "CSS", "Git");
        addJob(3, "Cloud Engineer", "Run and automate our cloud infrastructure.", 2, 3,
                "AWS", "Docker", "Linux", "Terraform");
        addJob(4, "Data Analyst", "Turn company data into clear dashboards and reports.", 1, 3,
                "Python", "SQL", "Excel", "Power BI");
        addJob(5, "QA Engineer", "Test web applications and automate regression tests.", 1, 2,
                "Selenium", "Java", "SQL", "Jira");
    }

    private void addJob(int id, String name, String desc, int experience, int openings, String... skills) {
        JobPost job = new JobPost();
        job.setJobPostId(id);
        job.setPostName(name);
        job.setPostDesc(desc);
        job.setExperience(experience);
        job.setOpenings(openings);
        job.setSkills(new ArrayList<>(Arrays.asList(skills)));
        jobRepo.save(job);
    }

    private void seedCandidates() {
        String pw = encoder.encode("demo123");
        String bach = "Bachelor's degree (B.Tech, B.E, BCA, B.Sc)";
        String mast = "Master's degree (M.Tech, MCA, M.Sc, MBA)";
        String dip = "Diploma";
        // name, job, qualification, years, skills, certificate ids
        Object[][] rows = {
            {"Aarav Mehta", "Java Backend Developer", mast, 4, "Java,Spring Boot,MySQL,REST,Git", "AWS-2024-SAA7X2,NPTEL-2023-DS4821"},
            {"Diya Nair", "Java Backend Developer", bach, 3, "Java,Spring Boot,MySQL", "MSFT-2024-AZ9001"},
            {"Rohan Das", "Java Backend Developer", bach, 1, "Java,Git", ""},
            {"Sneha Iyer", "Frontend Developer", bach, 2, "JavaScript,React,HTML,CSS", "META-2024-FE5521"},
            {"Kabir Singh", "Frontend Developer", dip, 1, "HTML,CSS,JavaScript", ""},
            {"Meera Joshi", "Cloud Engineer", mast, 3, "AWS,Docker,Linux", "AWS-2024-SAA7X2,GCP-2023-ACE91Q"},
            {"Imran Khan", "Cloud Engineer", bach, 2, "Docker,Linux", "XYZ-2022-ABCD12"},
            {"Pooja Rao", "Data Analyst", bach, 2, "Python,SQL,Excel", "NPTEL-2023-DS4821"},
            {"Vikram Patel", "Data Analyst", bach, 0, "Excel,SQL", ""},
            {"Ananya Bose", "QA Engineer", bach, 2, "Selenium,Java,SQL", "BAD ID"},
        };
        int id = candidateRepo.findMaxId();
        for (Object[] r : rows) {
            id++;
            Candidate c = new Candidate();
            c.setId(id);
            c.setFullName((String) r[0]);
            c.setEMail("demo" + id + "@example.com");
            c.setNumber("98765000" + String.format("%02d", id));
            c.setPassword(pw);
            c.setPosition((String) r[1]);
            c.setQualification((String) r[2]);
            c.setExperience((Integer) r[3]);
            c.setSkills(new ArrayList<>(Arrays.asList(((String) r[4]).split(","))));
            c.setCreatedAt(LocalDateTime.now().minusDays(id));
            candidateRepo.save(c);

            String certs = (String) r[5];
            if (!certs.isEmpty()) {
                for (String credential : certs.split(",")) {
                    VerificationResult result = CertificateVerifier.verify(credential);
                    CandidateCertificate cc = new CandidateCertificate();
                    cc.setCandidateId(id);
                    cc.setTitle("Certificate " + credential.split("-")[0]);
                    cc.setIssuer(credential.split("-")[0]);
                    cc.setCredentialId(credential);
                    cc.setIssueYear(2023);
                    cc.setStatus(result.getStatus());
                    cc.setNote(result.getNote());
                    certificateRepo.save(cc);
                }
            }
        }
    }

    private void seedEvents() {
        addEvent("Campus Hiring Webinar", "Online", 7, "11:00 AM");
        addEvent("Resume Review Clinic", "Online", 12, "4:00 PM");
        addEvent("Walk-in Technical Round", "Head Office", 20, "9:30 AM");
        addEvent("Open Day: Meet the Team", "Head Office", 30, "2:00 PM");
    }

    private void addEvent(String title, String mode, int daysFromNow, String time) {
        PortalEvent e = new PortalEvent();
        e.setTitle(title);
        e.setMode(mode);
        e.setEventDate(LocalDate.now().plusDays(daysFromNow));
        e.setEventTime(time);
        eventRepo.save(e);
    }

    private void seedNews() {
        addNews("Hiring", "15 vacancies open across five teams",
                "Applications for the new batch are open. Register, add your certificates and see your score.", 1);
        addNews("Company", "New cloud centre opens next quarter",
                "The cloud engineering team is growing and will move into a new floor.", 6);
        addNews("Tips", "How to get a better score",
                "Upload your resume, add verified certificates and list the skills the job asks for.", 10);
    }

    private void addNews(String tag, String title, String text, int daysAgo) {
        NewsItem n = new NewsItem();
        n.setTag(tag);
        n.setTitle(title);
        n.setText(text);
        n.setPublishedOn(LocalDate.now().minusDays(daysAgo));
        newsRepo.save(n);
    }
}
