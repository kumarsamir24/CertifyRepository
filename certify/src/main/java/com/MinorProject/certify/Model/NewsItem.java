package com.MinorProject.certify.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** A company news item shown on the candidate home page. */
@Data
@NoArgsConstructor
@Entity
public class NewsItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String tag;           // Hiring, Product, People ...
    private String title;
    @Column(length = 1000)
    private String text;
    private LocalDate publishedOn;
}
