package com.MinorProject.certify.logic;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/**
 * Reads the text of a PDF file using the Apache PDFBox library (added in pom.xml).
 * It is kept in its own small class so that only this file depends on PDFBox.
 */
public class PdfTextReader {

    public static String read(byte[] pdfBytes) throws Exception {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
}
