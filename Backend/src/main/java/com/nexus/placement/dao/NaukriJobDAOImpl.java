package com.nexus.placement.dao;

import com.nexus.placement.model.NaukriJob;
import com.nexus.placement.util.AppLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
public class NaukriJobDAOImpl implements NaukriJobDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public NaukriJobDAOImpl(@Qualifier("naukriJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<NaukriJob> ROW_MAPPER = new RowMapper<>() {
        @Override
        public NaukriJob mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            return new NaukriJob(
                    rs.getString("uniq_id"),
                    rs.getString("crawl_timestamp"),
                    rs.getString("job_title"),
                    rs.getString("job_salary"),
                    rs.getString("job_experience_required"),
                    rs.getString("key_skills"),
                    rs.getString("role_category"),
                    rs.getString("location"),
                    rs.getString("functional_area"),
                    rs.getString("industry"),
                    rs.getString("role")
            );
        }
    };

    @Override
    public Map<String, Object> findJobs(String search, String location, String experience, String roleCategory, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 12;
        if (size > 100) size = 100;
        int offset = (page - 1) * size;

        StringBuilder whereClause = new StringBuilder(" WHERE 1=1 ");
        List<Object> countParams = new ArrayList<>();
        List<Object> queryParams = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            String s = "%" + search.trim().toLowerCase() + "%";
            whereClause.append(" AND (LOWER(job_title) LIKE ? OR LOWER(key_skills) LIKE ? OR LOWER(role) LIKE ? OR LOWER(industry) LIKE ?) ");
            countParams.add(s);
            countParams.add(s);
            countParams.add(s);
            countParams.add(s);
            queryParams.add(s);
            queryParams.add(s);
            queryParams.add(s);
            queryParams.add(s);
        }

        if (location != null && !location.trim().isEmpty() && !location.equalsIgnoreCase("ALL")) {
            whereClause.append(" AND LOWER(location) LIKE ? ");
            String l = "%" + location.trim().toLowerCase() + "%";
            countParams.add(l);
            queryParams.add(l);
        }

        if (experience != null && !experience.trim().isEmpty() && !experience.equalsIgnoreCase("ALL")) {
            whereClause.append(" AND LOWER(job_experience_required) LIKE ? ");
            String exp = "%" + experience.trim().toLowerCase() + "%";
            countParams.add(exp);
            queryParams.add(exp);
        }

        if (roleCategory != null && !roleCategory.trim().isEmpty() && !roleCategory.equalsIgnoreCase("ALL")) {
            whereClause.append(" AND LOWER(role_category) LIKE ? ");
            String rc = "%" + roleCategory.trim().toLowerCase() + "%";
            countParams.add(rc);
            queryParams.add(rc);
        }

        String countSql = "SELECT COUNT(*) FROM jobs " + whereClause;
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, countParams.toArray());
        long totalRecords = total != null ? total : 0;

        String querySql = "SELECT uniq_id, crawl_timestamp, job_title, job_salary, job_experience_required, " +
                "key_skills, role_category, location, functional_area, industry, role " +
                "FROM jobs " + whereClause +
                "ORDER BY uniq_id ASC LIMIT ? OFFSET ?";

        queryParams.add(size);
        queryParams.add(offset);

        List<NaukriJob> jobs = jdbcTemplate.query(querySql, ROW_MAPPER, queryParams.toArray());

        int totalPages = (int) Math.ceil((double) totalRecords / size);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("jobs", jobs);
        result.put("total", totalRecords);
        result.put("page", page);
        result.put("size", size);
        result.put("totalPages", totalPages);

        return result;
    }

    @Override
    public NaukriJob findByUniqId(String uniqId) {
        if (uniqId == null || uniqId.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT uniq_id, crawl_timestamp, job_title, job_salary, job_experience_required, " +
                "key_skills, role_category, location, functional_area, industry, role " +
                "FROM jobs WHERE uniq_id = ? LIMIT 1";
        try {
            List<NaukriJob> list = jdbcTemplate.query(sql, ROW_MAPPER, uniqId.trim());
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            AppLogger.severe("[NaukriJobDAO] Error retrieving job by uniqId: " + uniqId, e);
            return null;
        }
    }

    @Override
    public List<String> getDistinctLocations(int limit) {
        String sql = "SELECT DISTINCT location FROM jobs WHERE location IS NOT NULL AND TRIM(location) != '' ORDER BY location ASC LIMIT ?";
        return jdbcTemplate.queryForList(sql, String.class, limit > 0 ? limit : 50);
    }

    @Override
    public List<String> getDistinctRoleCategories(int limit) {
        String sql = "SELECT DISTINCT role_category FROM jobs WHERE role_category IS NOT NULL AND TRIM(role_category) != '' ORDER BY role_category ASC LIMIT ?";
        return jdbcTemplate.queryForList(sql, String.class, limit > 0 ? limit : 50);
    }

    @Override
    public List<String> getDistinctExperiences(int limit) {
        String sql = "SELECT DISTINCT job_experience_required FROM jobs WHERE job_experience_required IS NOT NULL AND TRIM(job_experience_required) != '' ORDER BY job_experience_required ASC LIMIT ?";
        return jdbcTemplate.queryForList(sql, String.class, limit > 0 ? limit : 50);
    }
}
