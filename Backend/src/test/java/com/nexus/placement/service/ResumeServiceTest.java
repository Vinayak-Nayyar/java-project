package com.nexus.placement.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ResumeServiceTest {

    private static byte[] pdfWith(String... lines) throws IOException {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                cs.setLeading(14);
                cs.newLineAtOffset(40, 740);
                for (String l : lines) {
                    cs.showText(l);
                    cs.newLine();
                }
                cs.endText();
            }
            doc.save(out);
            return out.toByteArray();
        }
    }

    @Test
    void extractsTextFromRealPdf() throws IOException {
        String text = ResumeService.extractText(pdfWith("EDUCATION", "Skills: Java, Spring Boot, MySQL"));
        assertTrue(text.contains("Spring Boot"));
        assertTrue(text.contains("EDUCATION"));
    }

    @Test
    void rejectsNonPdfBytes() {
        assertThrows(IOException.class, () -> ResumeService.extractText("hello world, not a pdf".getBytes()));
    }

    @Test
    void rejectsEmptyAndOversizedFiles() {
        assertThrows(IOException.class, () -> ResumeService.extractText(new byte[0]));
        byte[] big = new byte[ResumeService.MAX_BYTES + 1];
        System.arraycopy("%PDF-".getBytes(), 0, big, 0, 5);
        assertThrows(IOException.class, () -> ResumeService.extractText(big));
    }

    @Test
    void rejectsCorruptPdf() {
        assertThrows(IOException.class, () -> ResumeService.extractText("%PDF-1.4 garbage garbage".getBytes()));
    }
}
