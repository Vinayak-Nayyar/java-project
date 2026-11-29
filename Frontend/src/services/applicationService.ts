import { api, ApiError } from './api';
import { Application, ApplicationStatus } from '../types/Application';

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
   * Throws if the backend is unreachable; callers show the error.
   */
  async getStudentApplications(studentId: number): Promise<Application[]> {
    const data = await api.get<Application[]>(`/applications/student/${studentId}`);
    return Array.isArray(data) ? data : [];
  },

  /**
   * Retrieves all applicants for a given job via GET /api/applications/job/{jobId}.
   */
  async getJobApplicants(jobId: number): Promise<Application[]> {
    const data = await api.get<Application[]>(`/applications/job/${jobId}`);
    return Array.isArray(data) ? data : [];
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
