import { api, ApiError } from './api';
import { Application, ApplicationStatus } from '../types/Application';
import { MOCK_APPLICATIONS } from './mockData';

export interface ApplyResult {
  success: boolean;
  message: string;
  reason?: string;
}

export const applicationService = {
  /**
   * Submits a job application for a student via POST /api/applications/apply.
   * Passes studentId, jobId, and optional userId for reliable authorization.
   */
  async applyJob(studentId: number, jobId: number, userId?: number): Promise<ApplyResult> {
    try {
      const resp = await api.post<ApplyResult>('/applications/apply', {
        studentId,
        jobId,
        userId
      });
      return resp;
    } catch (err: any) {
      if (err instanceof ApiError && err.data) {
        return {
          success: false,
          message: err.data.message || err.message,
          reason: err.data.reason
        };
      }
      return {
        success: false,
        message: err.message || 'Failed to submit application. Please verify backend connection.'
      };
    }
  },

  /**
   * Retrieves applications submitted by a student via GET /api/applications/student/{studentId}.
   * Falls back gracefully to mock applications if backend is unreachable.
   */
  async getStudentApplications(studentId: number): Promise<Application[]> {
    try {
      const data = await api.get<Application[]>(`/applications/student/${studentId}`);
      if (Array.isArray(data) && data.length > 0) {
        return data;
      }
      return Array.isArray(data) ? data : [];
    } catch (err) {
      console.warn('[applicationService] Backend unavailable, using cached student applications:', err);
      return MOCK_APPLICATIONS.filter((a) => a.studentId === studentId || a.studentId === 1);
    }
  },

  /**
   * Retrieves all applicants for a given job via GET /api/applications/job/{jobId}.
   */
  async getJobApplicants(jobId: number): Promise<Application[]> {
    try {
      const data = await api.get<Application[]>(`/applications/job/${jobId}`);
      return Array.isArray(data) ? data : [];
    } catch (err) {
      console.warn('[applicationService] Error loading job applicants:', err);
      return MOCK_APPLICATIONS.filter((a) => a.jobId === jobId);
    }
  },

  /**
   * Updates application status to SHORTLISTED or REJECTED via PUT /api/applications/{id}/status.
   */
  async updateApplicationStatus(
    applicationId: number,
    status: ApplicationStatus
  ): Promise<{ success: boolean; message: string; status?: string }> {
    try {
      return await api.put<{ success: boolean; message: string; status?: string }>(
        `/applications/${applicationId}/status`,
        { status }
      );
    } catch (err: any) {
      console.error('[applicationService] Error updating application status:', err);
      return {
        success: false,
        message: err.message || 'Failed to update application status'
      };
    }
  }
};
