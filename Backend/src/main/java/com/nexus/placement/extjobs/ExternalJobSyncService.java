package com.nexus.placement.extjobs;

import com.nexus.placement.util.AppLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Duration;
import java.util.*;

/**
 * Pulls vacancies from the enabled free providers into external_jobs on a schedule.
 * To respect provider limits, a source is never fetched twice within MIN_GAP, even on a manual run.
 */
@Service
public class ExternalJobSyncService {

    /** Remotive asks for about 4 requests a day at most, so keep a gap of 6 hours. */
    static final Duration MIN_GAP = Duration.ofHours(6);

    private final List<ExternalJobProvider> providers;
    private final ExternalJobRepository repo;

    @Autowired
    public ExternalJobSyncService(List<ExternalJobProvider> providers, ExternalJobRepository repo) {
        this.providers = providers;
        this.repo = repo;
    }

    /** Runs every 6 hours, first run a minute after startup. Set nexus.external-jobs.sync-enabled=false to stop it. */
    @Scheduled(initialDelay = 60_000, fixedDelay = 6 * 60 * 60 * 1000)
    public void scheduledSync() {
        if ("false".equalsIgnoreCase(System.getenv("NEXUS_EXTERNAL_SYNC"))) return;
        try {
            syncAll();
        } catch (Exception e) {
            AppLogger.warning("[ExternalJobSync] Scheduled sync failed: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> syncAll() {
        List<Map<String, Object>> results = new ArrayList<>();
        for (ExternalJobProvider p : providers) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("source", p.name());
            if (!p.isEnabled()) {
                r.put("status", "SKIPPED");
                r.put("message", "Not configured (free API key not set).");
                results.add(r);
                continue;
            }
            Timestamp last;
            try {
                last = repo.lastSuccessfulSync(p.name());
            } catch (Exception e) {
                r.put("status", "FAILED");
                r.put("message", "Database not ready: " + e.getMessage());
                results.add(r);
                continue;
            }
            if (last != null && Duration.between(last.toInstant(), java.time.Instant.now()).compareTo(MIN_GAP) < 0) {
                r.put("status", "SKIPPED");
                r.put("message", "Synced less than " + MIN_GAP.toHours() + " hours ago (provider rate limit).");
                results.add(r);
                continue;
            }
            results.add(syncOne(p));
        }
        return results;
    }

    private Map<String, Object> syncOne(ExternalJobProvider p) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("source", p.name());
        Timestamp start = new Timestamp(System.currentTimeMillis() - 1000);
        try {
            List<ExternalJob> jobs = p.fetch();
            int inserted = 0, updated = 0;
            for (ExternalJob j : jobs) {
                if (repo.upsert(j)) inserted++; else updated++;
            }
            // Only retire old listings when the provider actually returned data.
            int deactivated = jobs.isEmpty() ? 0 : repo.deactivateUnseen(p.name(), start);
            repo.log(p.name(), jobs.size(), inserted, updated, deactivated, "OK", null);
            r.put("status", "OK");
            r.put("fetched", jobs.size());
            r.put("inserted", inserted);
            r.put("updated", updated);
            r.put("deactivated", deactivated);
            AppLogger.info("[ExternalJobSync] " + p.name() + ": fetched " + jobs.size() + ", new " + inserted + ", updated " + updated);
        } catch (Exception e) {
            try { repo.log(p.name(), 0, 0, 0, 0, "FAILED", e.getMessage()); } catch (Exception ignored) { }
            r.put("status", "FAILED");
            r.put("message", e.getMessage());
            AppLogger.warning("[ExternalJobSync] " + p.name() + " failed: " + e.getMessage());
        }
        return r;
    }

    public Map<String, Object> status() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("activeJobs", repo.activeCount());
        List<Map<String, Object>> srcs = new ArrayList<>();
        for (ExternalJobProvider p : providers) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("source", p.name());
            s.put("displayName", p.displayName());
            s.put("enabled", p.isEnabled());
            srcs.add(s);
        }
        m.put("sources", srcs);
        m.put("recentSyncs", repo.recentLog(6));
        return m;
    }
}
