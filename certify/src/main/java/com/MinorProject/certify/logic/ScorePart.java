package com.MinorProject.certify.logic;

import java.util.Locale;

/**
 * One line of the score breakdown, for example "Skills match: 24.0 out of 30".
 * (Plain Java class on purpose, so it is easy to read and to test.)
 */
public class ScorePart {
    private final String label;     // name shown to the user
    private final int max;          // the most points this part can give
    private final double points;    // points the candidate really got
    private final String note;      // short explanation

    public ScorePart(String label, int max, double points, String note) {
        this.label = label;
        this.max = max;
        this.points = points;
        this.note = note;
    }

    public String getLabel() { return label; }
    public int getMax() { return max; }
    public double getPoints() { return points; }
    public String getNote() { return note; }

    /** Points written with one decimal, for example "24.0". */
    public String getPointsText() {
        return String.format(Locale.ROOT, "%.1f", points);
    }

    /** Percentage used for the width of the progress bar (0 to 100). */
    public int getPercent() {
        if (max == 0) {
            return 0;
        }
        return (int) Math.round(points / max * 100);
    }
}
