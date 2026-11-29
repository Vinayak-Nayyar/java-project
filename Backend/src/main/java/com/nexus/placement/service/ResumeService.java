package com.nexus.placement.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Stores a student's resume PDF in MySQL and extracts its text for ATS analysis. */
@Service
public class ResumeService {

    public static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final int MAX_PAGES = 15;

    private final JdbcTemplate jdbc;

    @Autowired
    public ResumeService(@Qualifier("existingJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Checks the bytes really are a readable PDF and returns the extracted text. */
    public static String extractText(byte[] data) throws IOException {
        if (data == null || data.length == 0) throw new IOException("The file is empty.");
        if (data.length > MAX_BYTES) throw new IOException("The file is larger than 5 MB.");
        if (data.length < 5 || !new String(data, 0, 5, StandardCharsets.ISO_8859_1).equals("%PDF-")) {
            throw new IOException("This is not a PDF file.");
        }
        try (PDDocument doc = Loader.loadPDF(data)) {
            if (doc.isEncrypted()) throw new IOException("Password-protected PDFs are not supported.");
            if (doc.getNumberOfPages() > MAX_PAGES) throw new IOException("The PDF has more than " + MAX_PAGES + " pages.");
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(doc);
        }
    }

    public Map<String, Object> save(int studentId, String originalName, byte[] data) throws IOException {
        String text = extractText(data);
        String name = (originalName == null || originalName.isBlank()) ? "resume.pdf"
                : originalName.replaceAll("[^A-Za-z0-9._ -]", "_");
        if (name.length() > 200) name = name.substring(name.length() - 200);
        jdbc.update("INSERT INTO student_resumes (student_id, file_name, size_bytes, file_data, extracted_text) " +
                        "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE file_name = VALUES(file_name), " +
                        "size_bytes = VALUES(size_bytes), file_data = VALUES(file_data), " +
                        "extracted_text = VALUES(extracted_text), uploaded_at = CURRENT_TIMESTAMP",
                studentId, name, data.length, data, text);
        jdbc.update("UPDATE students SET resume_url = ? WHERE id = ?", "/api/students/" + studentId + "/resume", studentId);
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("fileName", name);
        info.put("sizeBytes", data.length);
        info.put("extractedWords", text.isBlank() ? 0 : text.trim().split("\\s+").length);
        return info;
    }

    public Map<String, Object> info(int studentId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT file_name AS fileName, size_bytes AS sizeBytes, uploaded_at AS uploadedAt " +
                        "FROM student_resumes WHERE student_id = ?", studentId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public byte[] file(int studentId) {
        List<byte[]> rows = jdbc.query("SELECT file_data FROM student_resumes WHERE student_id = ?",
                (rs, i) -> rs.getBytes(1), studentId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public String text(int studentId) {
        List<String> rows = jdbc.query("SELECT extracted_text FROM student_resumes WHERE student_id = ?",
                (rs, i) -> rs.getString(1), studentId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void delete(int studentId) {
        jdbc.update("DELETE FROM student_resumes WHERE student_id = ?", studentId);
        jdbc.update("UPDATE students SET resume_url = NULL WHERE id = ?", studentId);
    }

    public void saveAnalysis(int studentId, String target, int score, String engine, String json) {
        jdbc.update("INSERT INTO resume_analyses (student_id, target_label, score, engine, result_json) VALUES (?, ?, ?, ?, ?)",
                studentId, target, score, engine, json);
    }

    public List<Map<String, Object>> history(int studentId) {
        return jdbc.queryForList("SELECT id, target_label AS target, score, engine, created_at AS createdAt " +
                "FROM resume_analyses WHERE student_id = ? ORDER BY created_at DESC LIMIT 20", studentId);
    }
}
