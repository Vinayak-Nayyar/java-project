package com.nexus.placement.dao;

import com.nexus.placement.model.NaukriJob;

import java.util.List;
import java.util.Map;

/**
 * Data Access Object interface for querying the 30,000 Naukri jobs dataset.
 */
public interface NaukriJobDAO {
    Map<String, Object> findJobs(String search, String location, String experience, String roleCategory, int page, int size);
    NaukriJob findByUniqId(String uniqId);
    List<String> getDistinctLocations(int limit);
    List<String> getDistinctRoleCategories(int limit);
    List<String> getDistinctExperiences(int limit);
}
