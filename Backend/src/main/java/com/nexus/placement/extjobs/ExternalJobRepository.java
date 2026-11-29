package com.nexus.placement.extjobs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.*;

/** JDBC access for the external_jobs table (never touches campus jobs or the Naukri dataset). */
@Repository
public class ExternalJobRepository {

    private final JdbcTemplate jdbc;

    @Autowired
    public ExternalJobRepository(@Qualifier("existingJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** @return true if a new row was inserted, false if an existing one was updated. */
    public boolean upsert(ExternalJob j) {
        int exists = Optional.ofNullable(jdbc.queryForObject(
                "SELECT COUNT(*) FROM external_jobs WHERE source = ? AND source_job_id = ?",
                Integer.class, j.source(), j.sourceJobId())).orElse(0);
        jdbc.update("INSERT INTO external_jobs (source, source_job_id, title, company, location, job_type, category, tags, " +
                        "salary_text, description, apply_url, published_at, last_seen_at, active) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, 1) " +
                        "ON DUPLICATE KEY UPDATE title = VALUES(title), company = VALUES(company), location = VALUES(location), " +
                        "job_type = VALUES(job_type), category = VALUES(category), tags = VALUES(tags), " +
                        "salary_text = VALUES(salary_text), description = VALUES(description), apply_url = VALUES(apply_url), " +
                        "published_at = VALUES(published_at), last_seen_at = CURRENT_TIMESTAMP, active = 1",
                j.source(), j.sourceJobId(), j.title(), j.company(), j.location(), j.jobType(), j.category(), j.tags(),
                j.salaryText(), j.description(), j.applyUrl(),
                j.publishedAt() == null ? null : Timestamp.valueOf(j.publishedAt()));
        return exists == 0;
    }

    /** Marks jobs a source no longer lists as inactive (they are kept, not deleted). */
    public int deactivateUnseen(String source, Timestamp syncStart) {
        return jdbc.update("UPDATE external_jobs SET active = 0 WHERE source = ? AND active = 1 AND last_seen_at < ?",
                source, syncStart);
    }

    public Map<String, Object> search(String q, String location, String type, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 12;
        if (size > 50) size = 50;
        StringBuilder where = new StringBuilder(" WHERE active = 1 ");
        List<Object> params = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            String like = "%" + q.trim().toLowerCase() + "%";
            where.append(" AND (LOWER(title) LIKE ? OR LOWER(company) LIKE ? OR LOWER(tags) LIKE ? OR LOWER(description) LIKE ?) ");
            for (int i = 0; i < 4; i++) params.add(like);
        }
        if (location != null && !location.isBlank() && !location.equalsIgnoreCase("ALL")) {
            where.append(" AND LOWER(location) LIKE ? ");
            params.add("%" + location.trim().toLowerCase() + "%");
        }
        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("ALL")) {
            where.append(" AND LOWER(job_type) = ? ");
            params.add(type.trim().toLowerCase());
        }
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM external_jobs" + where, Long.class, params.toArray());
        List<Object> qp = new ArrayList<>(params);
        qp.add(size);
        qp.add((page - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(SELECT + where +
                " ORDER BY published_at DESC, id DESC LIMIT ? OFFSET ?", qp.toArray());
        Map<String, Object> out = new LinkedHashMap<>();
        long t = total == null ? 0 : total;
        out.put("jobs", rows);
        out.put("total", t);
        out.put("page", page);
        out.put("size", size);
        out.put("totalPages", (int) Math.ceil((double) t / size));
        return out;
    }

    private static final String SELECT = "SELECT id, source, source_job_id AS sourceJobId, title, company, location, " +
            "job_type AS jobType, category, tags, salary_text AS salaryText, description, apply_url AS applyUrl, " +
            "published_at AS publishedAt, fetched_at AS fetchedAt FROM external_jobs";

    public Map<String, Object> findById(int id) {
        List<Map<String, Object>> rows = jdbc.queryForList(SELECT + " WHERE id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void log(String source, int fetched, int inserted, int updated, int deactivated, String status, String message) {
        jdbc.update("INSERT INTO external_job_sync_log (source, fetched, inserted, updated, deactivated, status, message) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)", source, fetched, inserted, updated, deactivated, status,
                message == null ? null : (message.length() > 500 ? message.substring(0, 500) : message));
    }

    public Timestamp lastSuccessfulSync(String source) {
        List<Timestamp> r = jdbc.query("SELECT MAX(started_at) FROM external_job_sync_log WHERE source = ? AND status = 'OK'",
                (rs, i) -> rs.getTimestamp(1), source);
        return r.isEmpty() ? null : r.get(0);
    }

    public List<Map<String, Object>> recentLog(int limit) {
        return jdbc.queryForList("SELECT source, started_at AS startedAt, fetched, inserted, updated, deactivated, status, message " +
                "FROM external_job_sync_log ORDER BY id DESC LIMIT ?", limit);
    }

    public long activeCount() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM external_jobs WHERE active = 1", Long.class);
        return n == null ? 0 : n;
    }
}
