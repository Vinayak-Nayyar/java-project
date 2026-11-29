import { api, ApiError } from './api';
import { Job } from '../types/Job';
import { NaukriJob, NaukriJobPageResponse, JobFilterOptions } from '../types/NaukriJob';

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
      console.error('[jobService] Could not load campus jobs:', err);
      throw err;
    }
  },

  /**
   * Retrieves single campus job details by numeric ID.
   */
  async getJobById(id: number): Promise<Job> {
    return await api.get<Job>(`/jobs/${id}`);
  },

  /**
   * Retrieves jobs posted by a specific company.
   */
  async getJobsByCompany(companyId: number): Promise<Job[]> {
    return await api.get<Job[]>(`/companies/${companyId}/jobs`);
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
    const data = await api.get<Job[]>(`/jobs/eligible/${studentId}`);
    return Array.isArray(data) ? data : [];
  }
};
