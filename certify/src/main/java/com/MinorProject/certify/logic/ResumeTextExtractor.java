package com.MinorProject.certify.logic;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Reads the text of an uploaded resume so we can look for skills inside it.
 *
 *   .txt   -> read directly
 *   .docx  -> a .docx is a zip file; the text is in word/document.xml
 *   .pdf   -> read with the PDFBox library (see PdfTextReader)
 *   .doc   -> old binary format, not supported (returns null)
 */
public class ResumeTextExtractor {

    private static final int MAX_BYTES = 5_000_000;   // never read more than 5 MB of text

    /** Returns the text of the resume, or null when the file type cannot be read. */
    public static String extract(String fileName, byte[] data) {
        if (fileName == null || data == null) {
            return null;
        }
        String name = fileName.toLowerCase();
        try {
            if (name.endsWith(".txt")) {
                return new String(data, StandardCharsets.UTF_8);
            }
            if (name.endsWith(".docx")) {
                return readDocx(data);
            }
            if (name.endsWith(".pdf")) {
                return PdfTextReader.read(data);
            }
        } catch (Exception e) {
            // A damaged or unusual file: treat it as "cannot read" instead of crashing.
            return null;
        }
        return null;
    }

    // Opens the .docx zip, finds word/document.xml and removes the XML tags.
    private static String readDocx(byte[] data) throws Exception {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(data))) {
            ZipEntry entry = zip.getNextEntry();
            while (entry != null) {
                if (entry.getName().equals("word/document.xml")) {
                    String xml = new String(zip.readNBytes(MAX_BYTES), StandardCharsets.UTF_8);
                    xml = xml.replace("</w:p>", "\n").replace("<w:tab/>", " ");
                    xml = xml.replaceAll("<[^>]+>", "");           // remove all other tags
                    xml = xml.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                             .replace("&quot;", "\"").replace("&apos;", "'");
                    return xml;
                }
                entry = zip.getNextEntry();
            }
        }
        return null;
    }

    /**
     * Returns those skills from "skillsToLookFor" that appear in the text.
     * A skill must stand on its own: "Java" is NOT found inside "JavaScript".
     */
    public static List<String> findSkills(String text, List<String> skillsToLookFor) {
        List<String> found = new ArrayList<>();
        if (text == null) {
            return found;
        }
        for (String skill : skillsToLookFor) {
            if (skill == null || skill.isBlank()) {
                continue;
            }
            // (?<![A-Za-z0-9]) = not preceded by a letter or digit, (?![A-Za-z0-9]) = not followed by one
            Pattern pattern = Pattern.compile("(?<![A-Za-z0-9])" + Pattern.quote(skill.trim()) + "(?![A-Za-z0-9])",
                    Pattern.CASE_INSENSITIVE);
            boolean alreadyAdded = false;
            for (String f : found) {
                if (f.equalsIgnoreCase(skill.trim())) {
                    alreadyAdded = true;
                }
            }
            if (!alreadyAdded && pattern.matcher(text).find()) {
                found.add(skill.trim());
            }
        }
        return found;
    }
}
