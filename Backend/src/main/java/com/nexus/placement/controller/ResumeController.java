package com.nexus.placement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.placement.ats.AiFeedbackClient;
import com.nexus.placement.ats.AtsAnalyzer;
import com.nexus.placement.model.Job;
import com.nexus.placement.model.NaukriJob;
import com.nexus.placement.security.AuthInterceptor;
import com.nexus.placement.security.TokenService;
import com.nexus.placement.service.JobService;
import com.nexus.placement.service.NaukriJobService;
import com.nexus.placement.service.ResumeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * Resume upload (PDF) and ATS analysis. Access rules (own records only for students,
 * everything for admins) are enforced centrally by AuthInterceptor.
 */
@RestController
@RequestMapping("/api/students/{studentId}/resume")
public class ResumeController {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ResumeService resumeService;
    private final NaukriJobService naukriJobService;
    private final JobService jobService = new JobService();

    @Autowired
    public ResumeController(ResumeService resumeService, NaukriJobService naukriJobService) {
        this.resumeService = resumeService;
        this.naukriJobService = naukriJobService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> upload(@PathVariable int studentId,
                                                      @RequestParam("file") MultipartFile file,
                                                      HttpServletRequest request) {
        Map<String, Object> resp = new LinkedHashMap<>();
        if (!isSelfOrAdmin(request, studentId)) return forbidden(resp);
        try {
            String name = file.getOriginalFilename();
            if (name == null || !name.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                return bad(resp, "Only PDF files (.pdf) are accepted.");
            }
            Map<String, Object> info = resumeService.save(studentId, name, file.getBytes());
            resp.put("success", true);
            resp.put("message", "Resume uploaded.");
            resp.put("resume", info);
            return ResponseEntity.ok(resp);
        } catch (java.io.IOException e) {
            return bad(resp, e.getMessage());
        } catch (org.springframework.dao.DataAccessException e) {
            resp.put("success", false);
            resp.put("message", "The database could not store the resume. Check that MySQL is running.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
        }
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info(@PathVariable int studentId, HttpServletRequest request) {
        Map<String, Object> resp = new LinkedHashMap<>();
        if (!isSelfOrAdmin(request, studentId)) return forbidden(resp);
        Map<String, Object> info = resumeService.info(studentId);
        resp.put("success", true);
        resp.put("resume", info);
        return ResponseEntity.ok(resp);
    }

    @GetMapping
    public ResponseEntity<byte[]> download(@PathVariable int studentId, HttpServletRequest request) {
        if (!isSelfOrAdmin(request, studentId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        byte[] data = resumeService.file(studentId);
        if (data == null) return ResponseEntity.notFound().build();
        Map<String, Object> info = resumeService.info(studentId);
        String name = info != null ? String.valueOf(info.get("fileName")) : "resume.pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + name + "\"")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_PDF))
                .body(data);
    }

    @DeleteMapping
    public ResponseEntity<Map<String, Object>> remove(@PathVariable int studentId, HttpServletRequest request) {
        Map<String, Object> resp = new LinkedHashMap<>();
        if (!isSelfOrAdmin(request, studentId)) return forbidden(resp);
        resumeService.delete(studentId);
        resp.put("success", true);
        resp.put("message", "Resume removed.");
        return ResponseEntity.ok(resp);
    }

    /**
     * POST /api/students/{id}/resume/analyze
     * Body (all optional): naukriUniqId | jobId (campus job) | targetRole | jobDescription
     */
    @PostMapping("/analyze")
    public ResponseEntity<Map<String, Object>> analyze(@PathVariable int studentId,
                                                       @RequestBody(required = false) Map<String, Object> body,
                                                       HttpServletRequest request) {
        Map<String, Object> resp = new LinkedHashMap<>();
        if (!isSelfOrAdmin(request, studentId)) return forbidden(resp);
        String text = resumeService.text(studentId);
        if (text == null) return bad(resp, "Upload your resume (PDF) first.");

        Set<String> keywords = new LinkedHashSet<>();
        String label = null;
        if (body != null) {
            try {
                if (body.get("naukriUniqId") instanceof String uid && !uid.isBlank()) {
                    NaukriJob nj = naukriJobService.getJobByUniqId(uid);
                    if (nj == null) return bad(resp, "That job was not found.");
                    label = nj.getJobTitle();
                    keywords.addAll(splitSkills(nj.getKeySkills()));
                    keywords.addAll(AtsAnalyzer.extractSkills(nj.getJobTitle() + " " + nj.getRole()));
                } else if (body.get("jobId") instanceof Number n) {
                    Job job = jobService.getJobById(n.intValue());
                    if (job == null) return bad(resp, "That job was not found.");
                    label = job.getTitle() + (job.getCompanyName() != null ? " at " + job.getCompanyName() : "");
                    keywords.addAll(AtsAnalyzer.extractSkills(job.getTitle() + " " + job.getDescription()));
                } else if (body.get("jobDescription") instanceof String jd && !jd.isBlank()) {
                    label = body.get("targetRole") instanceof String tr && !tr.isBlank() ? tr.trim() : "Pasted job description";
                    keywords.addAll(AtsAnalyzer.extractSkills(jd));
                } else if (body.get("targetRole") instanceof String tr && !tr.isBlank()) {
                    label = tr.trim();
                    keywords.addAll(AtsAnalyzer.extractSkills(tr));
                }
            } catch (RuntimeException e) {
                return bad(resp, "Could not load the selected job.");
            }
        }

        Map<String, Object> result = AtsAnalyzer.analyze(text, keywords, label);
        String ai = AiFeedbackClient.narrative(text, result, label);
        if (ai != null) {
            result.put("aiFeedback", ai);
            result.put("engine", "offline-rules+llm");
        }
        try {
            resumeService.saveAnalysis(studentId, label, (Integer) result.get("score"),
                    String.valueOf(result.get("engine")), MAPPER.writeValueAsString(result));
        } catch (Exception ignored) {
            // History is a convenience; never fail the analysis because of it.
        }
        resp.put("success", true);
        resp.put("analysis", result);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> history(@PathVariable int studentId, HttpServletRequest request) {
        Map<String, Object> resp = new LinkedHashMap<>();
        if (!isSelfOrAdmin(request, studentId)) return forbidden(resp);
        resp.put("success", true);
        resp.put("history", resumeService.history(studentId));
        return ResponseEntity.ok(resp);
    }

    static List<String> splitSkills(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) return out;
        for (String s : raw.split("[,|;/\\n]+")) {
            String t = s.trim();
            if (t.length() >= 2 && t.length() <= 40) out.add(t);
        }
        return out;
    }

    private static boolean isSelfOrAdmin(HttpServletRequest request, int studentId) {
        TokenService.Claims c = AuthInterceptor.claims(request);
        return c != null && (c.isAdmin() || (c.isStudent() && c.studentId() == studentId));
    }

    private static ResponseEntity<Map<String, Object>> forbidden(Map<String, Object> resp) {
        resp.put("success", false);
        resp.put("message", "You can only access your own resume.");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(resp);
    }

    private static ResponseEntity<Map<String, Object>> bad(Map<String, Object> resp, String msg) {
        resp.put("success", false);
        resp.put("message", msg);
        return ResponseEntity.badRequest().body(resp);
    }
}
