package com.MinorProject.certify.logic;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeTextExtractorTest {

    private final List<String> skills = Arrays.asList("Java", "JavaScript", "Spring Boot", "C++", "CI/CD", "Node.js");

    @Test
    void textFileIsReadAndSkillsAreFound() {
        String text = ResumeTextExtractor.extract("cv.TXT", "I build apps with JavaScript and Spring Boot.".getBytes(StandardCharsets.UTF_8));
        List<String> found = ResumeTextExtractor.findSkills(text, skills);
        assertEquals(Arrays.asList("JavaScript", "Spring Boot"), found);   // "Java" alone is NOT found inside "JavaScript"
    }

    @Test
    void specialCharactersInSkillNamesWork() {
        List<String> found = ResumeTextExtractor.findSkills("Skills: c++, ci/cd and node.js.", skills);
        assertTrue(found.containsAll(Arrays.asList("C++", "CI/CD", "Node.js")));
    }

    @Test
    void docxTextIsReadFromTheZip() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            zip.putNextEntry(new ZipEntry("word/document.xml"));
            String xml = "<w:document><w:body><w:p><w:r><w:t>Expert in Ja</w:t></w:r><w:r><w:t>va &amp; Spring Boot</w:t></w:r></w:p></w:body></w:document>";
            zip.write(xml.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        String text = ResumeTextExtractor.extract("resume.docx", bytes.toByteArray());
        assertTrue(text.contains("Expert in Java & Spring Boot"));
        assertEquals(Arrays.asList("Java", "Spring Boot"), ResumeTextExtractor.findSkills(text, skills));
    }

    @Test
    void unknownOrBrokenFilesGiveNull() {
        assertNull(ResumeTextExtractor.extract("old.doc", new byte[]{1, 2, 3}));
        assertNull(ResumeTextExtractor.extract("broken.docx", new byte[]{1, 2, 3}));
        assertNull(ResumeTextExtractor.extract(null, null));
    }
}
