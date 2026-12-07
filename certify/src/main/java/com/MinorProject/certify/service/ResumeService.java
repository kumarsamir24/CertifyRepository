package com.MinorProject.certify.service;

import com.MinorProject.certify.Model.Candidate;
import com.MinorProject.certify.Repository.CandidateRepo;
import com.MinorProject.certify.logic.ResumeTextExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Saves the uploaded resume on disk and looks for skills inside it.
 *
 * FUTURE: for a real deployment keep the files in cloud storage (S3, Azure Blob ...)
 * and store only the file link in the database.
 */
@Service
public class ResumeService {

    private static final long MAX_SIZE = 5L * 1024 * 1024;   // 5 MB
    private static final String[] ALLOWED = {"pdf", "doc", "docx", "txt"};

    // Folder for the files. Set certify.upload-dir in application.properties to change it.
    @Value("${certify.upload-dir:uploads}")
    private String uploadDir;

    @Autowired
    private CandidateRepo repo;
    @Autowired
    private ScoreService scoreService;

    /** Stores the file and updates the candidate. Throws IllegalArgumentException for a bad file. */
    public void saveResume(Candidate candidate, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Choose a file first.");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("The file is larger than 5 MB.");
        }
        String originalName = file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename();
        String extension = extensionOf(originalName);
        if (!isAllowed(extension)) {
            throw new IllegalArgumentException("Upload a PDF, DOC, DOCX or TXT file.");
        }

        byte[] data = file.getBytes();

        // The stored name is made by us (never from the user's file name), so a bad name cannot harm the server.
        String storedName = candidate.getId() + "-" + UUID.randomUUID() + "." + extension;
        Path folder = Paths.get(uploadDir, "resumes").toAbsolutePath().normalize();
        Files.createDirectories(folder);
        Files.write(folder.resolve(storedName), data);

        // Remove the previous resume of this candidate
        if (candidate.getResumeFileName() != null) {
            Files.deleteIfExists(folder.resolve(candidate.getResumeFileName()));
        }

        // Read the text and look for the skills of the job and the skills the candidate listed
        String text = ResumeTextExtractor.extract(originalName, data);
        List<String> lookFor = new ArrayList<>(scoreService.neededSkills(candidate.getPosition()));
        if (candidate.getSkills() != null) {
            lookFor.addAll(candidate.getSkills());
        }
        List<String> found = ResumeTextExtractor.findSkills(text, lookFor);

        candidate.setResumeFileName(storedName);
        candidate.setResumeOriginalName(originalName.length() > 120 ? originalName.substring(0, 120) : originalName);
        candidate.setResumeSize(file.getSize());
        candidate.setResumeReadable(text != null);
        candidate.setResumeSkills(String.join(",", found));
        repo.save(candidate);
    }

    /** The stored file of this candidate, or null when there is none on disk. */
    public Path fileOf(Candidate candidate) {
        if (candidate.getResumeFileName() == null) {
            return null;
        }
        Path folder = Paths.get(uploadDir, "resumes").toAbsolutePath().normalize();
        Path file = folder.resolve(candidate.getResumeFileName()).normalize();
        if (!file.startsWith(folder) || !Files.exists(file)) {
            return null;
        }
        return file;
    }

    private static String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase();
    }

    private static boolean isAllowed(String extension) {
        for (String allowed : ALLOWED) {
            if (allowed.equals(extension)) {
                return true;
            }
        }
        return false;
    }
}
