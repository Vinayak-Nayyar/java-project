import { api, ApiError } from './api';
import { Job } from '../types/Job';
import { NaukriJob, NaukriJobPageResponse, JobFilterOptions } from '../types/NaukriJob';
import { MOCK_JOBS } from './mockData';

export interface JobFilterParams {
  [key: string]: string | number | boolean | undefined | null;
  search?: string;
  branch?: string;
  category?: string;
  location?: string;
  experience?: string;
  roleCategory?: string;
  page?: number;
  size?: number;
  sortBy?: string;
  filterExpired?: boolean;
  source?: string;
}

export const jobService = {
  /**
   * Retrieves paginated job records from Spring Boot MySQL backend.
   * Calls GET /api/jobs.
   */
  async getNaukriJobs(filters?: JobFilterParams): Promise<NaukriJobPageResponse> {
    const data = await api.get<NaukriJobPageResponse>('/jobs', { params: filters });
    return data;
  },

  /**
   * Retrieves single job details by unique ID (Naukri uniq_id).
   * Calls GET /api/jobs/{uniqId}.
   */
  async getNaukriJobById(uniqId: string): Promise<NaukriJob> {
    return await api.get<NaukriJob>(`/jobs/${uniqId}`);
  },

  /**
   * Retrieves distinct filter options (locations, role categories, experiences) from the database.
   * Calls GET /api/jobs/filters.
   */
  async getJobFilterOptions(): Promise<JobFilterOptions> {
    return await api.get<JobFilterOptions>('/jobs/filters');
  },

  /**
   * Retrieves campus placement jobs from Spring Boot MySQL backend.
   * Calls GET /api/jobs?source=campus.
   */
  async getJobs(filters?: JobFilterParams): Promise<Job[]> {
    try {
      const data = await api.get<any>('/jobs', { params: { ...filters, source: 'campus' } });
      if (Array.isArray(data)) {
        return data;
      }
      if (data && Array.isArray(data.jobs)) {
        return data.jobs;
      }
      return [];
    } catch (err) {
      console.warn('[jobService] Backend unavailable, filtering cached mock jobs:', err);
      let jobs = [...MOCK_JOBS];
      if (filters?.search) {
        const q = filters.search.toLowerCase();
        jobs = jobs.filter(
          (j) =>
            j.title.toLowerCase().includes(q) ||
            j.companyName.toLowerCase().includes(q) ||
            j.location.toLowerCase().includes(q)
        );
      }
      if (filters?.branch && filters.branch !== 'ALL') {
        jobs = jobs.filter(
          (j) =>
            j.eligibleBranch.includes(filters.branch!) ||
            j.eligibleBranch === 'All Branches'
        );
      }
      if (filters?.category) {
        const cat = filters.category.toLowerCase();
        if (cat === 'remote') jobs = jobs.filter((j) => j.location.toLowerCase() === 'remote');
        if (cat === 'internship') jobs = jobs.filter((j) => j.jobType === 'Internship');
        if (cat === 'highpackage') jobs = jobs.filter((j) => j.salaryPackage >= 14);
      }
      return jobs;
    }
  },

  /**
   * Retrieves single campus job details by numeric ID.
   */
  async getJobById(id: number): Promise<Job> {
    try {
      return await api.get<Job>(`/jobs/${id}`);
    } catch (err) {
      const match = MOCK_JOBS.find((j) => j.id === id);
      if (match) return match;
      throw err;
    }
  },

  /**
   * Retrieves jobs posted by a specific company.
   */
  async getJobsByCompany(companyId: number): Promise<Job[]> {
    try {
      return await api.get<Job[]>(`/companies/${companyId}/jobs`);
    } catch (err) {
      return MOCK_JOBS.filter((j) => j.companyId === companyId);
    }
  },

  /**
   * Creates a new job opportunity.
   */
  async createJob(job: Omit<Job, 'id' | 'createdAt'>): Promise<Job> {
    return await api.post<Job>('/jobs', job);
  },

  /**
   * Updates an existing job posting.
   */
  async updateJob(id: number, job: Partial<Job>): Promise<Job> {
    return await api.put<Job>(`/jobs/${id}`, job);
  },

  /**
   * Deletes a job posting by ID.
   */
  async deleteJob(id: number): Promise<boolean> {
    try {
      await api.delete<{ status: string; message: string }>(`/jobs/${id}`);
      return true;
    } catch (err) {
      if (err instanceof ApiError && err.status === 404) {
        return false;
      }
      throw err;
    }
  },

  /**
   * Retrieves jobs for which the student satisfies the eligibility criteria.
   * Calls GET /api/jobs/eligible/{studentId}.
   */
  async getEligibleJobs(studentId: number): Promise<Job[]> {
    try {
      const data = await api.get<Job[]>(`/jobs/eligible/${studentId}`);
      return Array.isArray(data) ? data : [];
    } catch (err) {
      console.warn('[jobService] Failed to load eligible jobs from backend:', err);
      return MOCK_JOBS.filter((j) => j.minCgpa <= 8.5);
    }
  }
};
