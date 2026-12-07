package com.MinorProject.certify.logic;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the score rules. Run with: mvn test */
class ScoreCalculatorTest {

    private final List<String> needed = Arrays.asList("Java", "Spring Boot", "MySQL", "REST API");

    @Test
    void emptyProfileGetsOnlyContactAndQualificationPoints() {
        ScoreResult r = ScoreCalculator.calculate("Diploma", 0, Collections.emptyList(), needed,
                false, Collections.emptyList(), false, Collections.emptyList());
        // Diploma 12 + contact details 2 = 14
        assertEquals(14, r.getTotal());
        assertFalse(r.isOnTrack());
        assertEquals(5, r.getParts().size());
    }

    @Test
    void perfectProfileGets100() {
        ScoreResult r = ScoreCalculator.calculate("Ph.D.", 8, needed, needed,
                true, needed, true, Arrays.asList("VERIFIED", "VERIFIED", "VERIFIED"));
        assertEquals(100, r.getTotal());
        assertTrue(r.isOnTrack());
    }

    @Test
    void skillsInResumeCountMoreThanSkillsOnlyListed() {
        ScoreResult listedOnly = ScoreCalculator.calculate("Diploma", 0, needed, needed,
                false, Collections.emptyList(), false, Collections.emptyList());
        ScoreResult inResume = ScoreCalculator.calculate("Diploma", 0, needed, needed,
                true, needed, false, Collections.emptyList());
        // listed only: 30 * 0.5 = 15 points, in resume: 30 points
        assertEquals(15.0, listedOnly.getParts().get(1).getPoints(), 0.001);
        assertEquals(30.0, inResume.getParts().get(1).getPoints(), 0.001);
    }

    @Test
    void certificatesAreCappedAt15AndRejectedGiveNothing() {
        ScoreResult r = ScoreCalculator.calculate("Diploma", 0, Collections.emptyList(), needed,
                false, Collections.emptyList(), false,
                Arrays.asList("VERIFIED", "VERIFIED", "VERIFIED", "VERIFIED", "PENDING", "REJECTED"));
        assertEquals(15.0, r.getParts().get(3).getPoints(), 0.001);
        ScoreResult rejectedOnly = ScoreCalculator.calculate("Diploma", 0, Collections.emptyList(), needed,
                false, Collections.emptyList(), false, Arrays.asList("REJECTED"));
        assertEquals(0.0, rejectedOnly.getParts().get(3).getPoints(), 0.001);
    }

    @Test
    void experienceCapsAtFiveYears() {
        ScoreResult five = ScoreCalculator.calculate("Diploma", 5, Collections.emptyList(), needed,
                false, Collections.emptyList(), false, Collections.emptyList());
        ScoreResult ten = ScoreCalculator.calculate("Diploma", 10, Collections.emptyList(), needed,
                false, Collections.emptyList(), false, Collections.emptyList());
        assertEquals(20.0, five.getParts().get(2).getPoints(), 0.001);
        assertEquals(20.0, ten.getParts().get(2).getPoints(), 0.001);
    }

    @Test
    void oldFreeTextQualificationsAreStillUnderstood() {
        assertEquals(18, ScoreCalculator.qualificationPoints("B.Tech in Computer Science"));
        assertEquals(22, ScoreCalculator.qualificationPoints("MCA"));
        assertEquals(0, ScoreCalculator.qualificationPoints("something else"));
        assertEquals(0, ScoreCalculator.qualificationPoints(null));
    }
}
