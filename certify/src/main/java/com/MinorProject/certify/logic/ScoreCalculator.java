package com.MinorProject.certify.logic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calculates the candidate score out of 100.
 *
 *   Qualification         25 points
 *   Skills match          30 points
 *   Experience            20 points
 *   Verified certificates 15 points
 *   Resume and profile    10 points
 *   -------------------------------
 *   Total                100 points
 *
 * This class does not touch the database or Spring. It only does maths on the values it receives,
 * so it is easy to understand, easy to change (edit the numbers below) and easy to test.
 */
public class ScoreCalculator {

    // The choices shown in the "Highest qualification" drop-down, and the points each one earns.
    public static final Map<String, Integer> QUALIFICATION_POINTS = new LinkedHashMap<>();
    static {
        QUALIFICATION_POINTS.put("Ph.D.", 25);
        QUALIFICATION_POINTS.put("Master's degree (M.Tech, MCA, M.Sc, MBA)", 22);
        QUALIFICATION_POINTS.put("Bachelor's degree (B.Tech, B.E, BCA, B.Sc)", 18);
        QUALIFICATION_POINTS.put("Diploma", 12);
        QUALIFICATION_POINTS.put("12th / Higher secondary", 6);
    }

    /**
     * Points for a qualification text. Texts from the drop-down are matched exactly.
     * Older free-text values (for example "B.Tech CSE") are matched by keywords.
     */
    public static int qualificationPoints(String qualification) {
        if (qualification == null) {
            return 0;
        }
        Integer exact = QUALIFICATION_POINTS.get(qualification);
        if (exact != null) {
            return exact;
        }
        String q = qualification.toLowerCase();
        if (q.contains("phd") || q.contains("ph.d") || q.contains("doctor")) { return 25; }
        if (q.contains("master") || q.contains("mca") || q.contains("m.tech") || q.contains("mtech")
                || q.contains("msc") || q.contains("m.sc") || q.contains("mba")) { return 22; }
        if (q.contains("bachelor") || q.contains("b.tech") || q.contains("btech") || q.contains("b.e")
                || q.contains("bca") || q.contains("bsc") || q.contains("b.sc")) { return 18; }
        if (q.contains("diploma")) { return 12; }
        if (q.contains("12") || q.contains("higher secondary")) { return 6; }
        return 0;
    }

    /**
     * @param qualification     highest qualification text
     * @param experienceYears   years of experience
     * @param candidateSkills   skills the candidate says they have
     * @param neededSkills      skills the job asks for
     * @param hasResume         true if a resume was uploaded
     * @param resumeSkills      skills found inside the resume text (empty if the file could not be read)
     * @param hasProfileLink    true if a LinkedIn / GitHub link was given
     * @param certificateStatus the status (VERIFIED, PENDING, REJECTED) of each certificate
     */
    public static ScoreResult calculate(String qualification, int experienceYears,
                                        List<String> candidateSkills, List<String> neededSkills,
                                        boolean hasResume, List<String> resumeSkills,
                                        boolean hasProfileLink, List<String> certificateStatus) {

        // --- Part 1: qualification (max 25) ---
        int qualificationScore = qualificationPoints(qualification);

        // --- Part 2: skills (max 30) ---
        // Every needed skill gives a "share": 1 if it is found inside the resume,
        // 0.5 if the candidate only says they have it, 0 otherwise.
        double shares = 0;
        for (String needed : neededSkills) {
            if (containsIgnoreCase(resumeSkills, needed)) {
                shares = shares + 1;
            } else if (containsIgnoreCase(candidateSkills, needed)) {
                shares = shares + 0.5;
            }
        }
        double skillsScore = 0;
        if (!neededSkills.isEmpty()) {
            skillsScore = 30 * shares / neededSkills.size();
        }

        // --- Part 3: experience (max 20). Five years or more gives full marks. ---
        double years = Math.min(Math.max(experienceYears, 0), 5);
        double experienceScore = years / 5 * 20;

        // --- Part 4: certificates (max 15). VERIFIED = 5 points, PENDING = 2.5 points. ---
        double certificateScore = 0;
        int verified = 0;
        int pending = 0;
        for (String status : certificateStatus) {
            if (CertificateVerifier.VERIFIED.equals(status)) {
                certificateScore = certificateScore + 5;
                verified++;
            } else if (CertificateVerifier.PENDING.equals(status)) {
                certificateScore = certificateScore + 2.5;
                pending++;
            }
        }
        certificateScore = Math.min(certificateScore, 15);   // never more than 15

        // --- Part 5: resume and profile (max 10). Contact details 2 + resume 6 + profile link 2 ---
        double profileScore = 2;
        if (hasResume) { profileScore = profileScore + 6; }
        if (hasProfileLink) { profileScore = profileScore + 2; }

        // --- Put the five parts together ---
        List<ScorePart> parts = new ArrayList<>();
        parts.add(new ScorePart("Qualification", 25, qualificationScore,
                qualification == null || qualification.isBlank() ? "Not given" : qualification));
        parts.add(new ScorePart("Skills match", 30, skillsScore,
                "Against " + neededSkills.size() + " skills needed for the job"));
        parts.add(new ScorePart("Experience", 20, experienceScore,
                experienceYears + " year(s). Full marks at 5 or more years"));
        parts.add(new ScorePart("Verified certificates", 15, certificateScore,
                verified + " verified, " + pending + " pending"));
        parts.add(new ScorePart("Resume and profile", 10, profileScore,
                hasResume ? "Resume received" : "No resume uploaded yet"));

        double total = 0;
        for (ScorePart part : parts) {
            total = total + part.getPoints();
        }
        return new ScoreResult((int) Math.round(total), parts);
    }

    // True if the list has the text, ignoring upper/lower case.
    private static boolean containsIgnoreCase(List<String> list, String text) {
        if (list == null) {
            return false;
        }
        for (String item : list) {
            if (item != null && item.trim().equalsIgnoreCase(text.trim())) {
                return true;
            }
        }
        return false;
    }
}
