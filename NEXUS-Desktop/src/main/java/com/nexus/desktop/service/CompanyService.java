package com.nexus.desktop.service;

import com.nexus.desktop.model.Company;
import com.nexus.desktop.model.CompanyDTO;

import java.util.ArrayList;
import java.util.List;

public class CompanyService {
    private final ApiClient apiClient;

    public CompanyService() {
        this(new ApiClient());
    }

    public CompanyService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<Company> getCompanies() {
        List<CompanyDTO> dtos = apiClient.getList("/api/companies", CompanyDTO.class);
        List<Company> list = new ArrayList<>();
        if (dtos != null) {
            for (CompanyDTO d : dtos) {
                Company c = new Company();
                c.setId(d.getId());
                c.setName(d.getName());
                c.setIndustry(d.getIndustry());
                c.setLocation(d.getLocation());
                c.setWebsite(d.getWebsite());
                c.setContactEmail(d.getContactEmail());
                c.setDescription(d.getDescription());
                list.add(c);
            }
        }
        return list;
    }

    public Company getCompanyById(int id) {
        return apiClient.get("/api/companies/" + id, Company.class);
    }

    public Company createCompany(Company company) {
        return apiClient.post("/api/companies", company, Company.class);
    }

    public Company updateCompany(int id, Company company) {
        return apiClient.put("/api/companies/" + id, company, Company.class);
    }

    public boolean deleteCompany(int id) {
        apiClient.delete("/api/companies/" + id, Void.class);
        return true;
    }
}
