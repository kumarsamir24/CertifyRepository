package com.MinorProject.certify.view;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/** One line of the admin "All candidates" table. */
@Data
@AllArgsConstructor
public class CandidateRow {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String position;
    private String qualification;
    private int experience;
    private List<String> skills;
    private String profileLink;
    private int score;
    private int verifiedCount;
    private int pendingCount;
    private boolean hasResume;
}
