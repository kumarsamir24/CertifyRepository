package com.MinorProject.certify.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Candidate {
    @Id
    private int id;
    private String fullName;
    private String eMail;
    private String number;
    private String password;          // stored as a BCrypt hash (never plain text)
    private String position;          // name of the job the candidate applied for
    private String qualification;
    private int experience;
    private String profileLink;
    private List<String> skills;

    // ---- new: resume details (the file itself is stored on disk, see ResumeService) ----
    private String resumeFileName;        // generated name of the stored file, null = no resume yet
    private String resumeOriginalName;    // name the candidate gave the file (only for display)
    private Long resumeSize;              // size in bytes
    private Boolean resumeReadable;       // true when the text could be read (txt, docx, pdf)
    private String resumeSkills;          // skills found inside the resume, comma separated

    private LocalDateTime createdAt;      // when the candidate registered
}
