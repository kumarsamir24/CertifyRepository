package com.MinorProject.certify.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** An upcoming company event shown on the candidate home page. */
@Data
@NoArgsConstructor
@Entity
public class PortalEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;
    private String mode;          // Online, Hybrid, In person ...
    private LocalDate eventDate;
    private String eventTime;     // text such as "4:00 PM IST"
}
