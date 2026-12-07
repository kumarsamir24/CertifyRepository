package com.MinorProject.certify.view;

import lombok.AllArgsConstructor;
import lombok.Data;

/** One line of the ranking table: the position of a candidate inside one job. */
@Data
@AllArgsConstructor
public class RankRow {
    private int rank;              // 1 = best score for that job
    private int candidateId;
    private String name;
    private String position;
    private int score;
    private int seats;             // number of vacancies of the job
    private boolean shortlisted;   // rank <= seats
    private boolean cutOff;        // true for the last shortlisted row (a line is drawn under it)
}
