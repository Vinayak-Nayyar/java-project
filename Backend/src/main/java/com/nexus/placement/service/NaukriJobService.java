package com.nexus.placement.service;

import com.nexus.placement.dao.NaukriJobDAO;
import com.nexus.placement.model.NaukriJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NaukriJobService {

    private final NaukriJobDAO naukriJobDAO;

    @Autowired
    public NaukriJobService(NaukriJobDAO naukriJobDAO) {
        this.naukriJobDAO = naukriJobDAO;
    }

    public Map<String, Object> getJobs(String search, String location, String experience, String roleCategory, int page, int size) {
        return naukriJobDAO.findJobs(search, location, experience, roleCategory, page, size);
    }

    public NaukriJob getJobByUniqId(String uniqId) {
        return naukriJobDAO.findByUniqId(uniqId);
    }

    public Map<String, List<String>> getFilterOptions() {
        Map<String, List<String>> filters = new LinkedHashMap<>();
        filters.put("locations", naukriJobDAO.getDistinctLocations(60));
        filters.put("roleCategories", naukriJobDAO.getDistinctRoleCategories(60));
        filters.put("experiences", naukriJobDAO.getDistinctExperiences(40));
        return filters;
    }
}
