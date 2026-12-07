package com.MinorProject.certify.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class JobPost {
    @Id
    private  int jobPostId;
    private  String postName;
    private String  postDesc;
    private int experience;
    private List<String> skills;

    // New: how many people the company wants to hire for this job (the "vacancies").
    // Integer (not int) so old rows that have no value yet still load.
    private Integer openings;

    // Own getter: an old row without a value counts as 1 opening.
    public int getOpenings() {
        return openings == null ? 1 : openings;
    }
}
