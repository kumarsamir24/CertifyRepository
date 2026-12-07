package com.MinorProject.certify.logic;

import java.util.List;

/** The final score out of 100 and the five parts it is made of. */
public class ScoreResult {
    private final int total;
    private final List<ScorePart> parts;

    public ScoreResult(int total, List<ScorePart> parts) {
        this.total = total;
        this.parts = parts;
    }

    public int getTotal() { return total; }
    public List<ScorePart> getParts() { return parts; }

    /** A score of 70 or more is "on track" for the shortlist. */
    public boolean isOnTrack() {
        return total >= 70;
    }
}
