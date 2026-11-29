package com.nexus.placement.controller;

import com.nexus.placement.extjobs.ExternalJobRepository;
import com.nexus.placement.extjobs.ExternalJobSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Live vacancies pulled from free job boards. These are external listings: students apply on the
 * original site via applyUrl. NEXUS does not record an application for them.
 */
@RestController
@RequestMapping("/api/external-jobs")
public class ExternalJobController {

    private final ExternalJobRepository repo;
    private final ExternalJobSyncService sync;

    @Autowired
    public ExternalJobController(ExternalJobRepository repo, ExternalJobSyncService sync) {
        this.repo = repo;
        this.sync = sync;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(@RequestParam(required = false) String search,
                                                    @RequestParam(required = false) String location,
                                                    @RequestParam(required = false) String type,
                                                    @RequestParam(required = false, defaultValue = "1") int page,
                                                    @RequestParam(required = false, defaultValue = "12") int size) {
        return ResponseEntity.ok(repo.search(search, location, type, page, size));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(sync.status());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> byId(@PathVariable int id) {
        Map<String, Object> job = repo.findById(id);
        if (job == null) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("status", "NOT_FOUND");
            err.put("message", "External job not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
        }
        return ResponseEntity.ok(job);
    }

    /** Admin only (enforced by AuthInterceptor). Respects provider rate limits. */
    @PostMapping("/sync")
    public ResponseEntity<List<Map<String, Object>>> syncNow() {
        return ResponseEntity.ok(sync.syncAll());
    }
}
