import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { jobService } from '../services/jobService';
import { applicationService } from '../services/applicationService';
import { Job } from '../types/Job';
import { Application, ApplicationStatus } from '../types/Application';

export const AdminApplicantsPage: React.FC = () => {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [selectedJobId, setSelectedJobId] = useState<number | null>(null);
  const [applicants, setApplicants] = useState<Application[]>([]);
  const [isLoadingJobs, setIsLoadingJobs] = useState<boolean>(true);
  const [isLoadingApplicants, setIsLoadingApplicants] = useState<boolean>(false);
  const [actionInProgressId, setActionInProgressId] = useState<number | null>(null);

  const [notification, setNotification] = useState<{ type: 'success' | 'danger'; message: string } | null>(null);

  const showNotification = (message: string, type: 'success' | 'danger' = 'success') => {
    setNotification({ type, message });
    setTimeout(() => setNotification(null), 4000);
  };

  // Load jobs on mount
  useEffect(() => {
    const loadJobs = async () => {
      setIsLoadingJobs(true);
      try {
        const data = await jobService.getJobs();
        setJobs(data);
        if (data.length > 0) {
          setSelectedJobId(data[0].id);
        }
      } catch (err: any) {
        console.error('[AdminApplicantsPage] Error loading jobs:', err);
        showNotification('Failed to load jobs list from backend.', 'danger');
      } finally {
        setIsLoadingJobs(false);
      }
    };
    loadJobs();
  }, []);

  // Load applicants whenever selectedJobId changes
  useEffect(() => {
    if (selectedJobId === null) return;

    const loadApplicants = async () => {
      setIsLoadingApplicants(true);
      try {
        const data = await applicationService.getJobApplicants(selectedJobId);
        setApplicants(data);
      } catch (err: any) {
        console.error('[AdminApplicantsPage] Error loading applicants:', err);
        showNotification('Failed to load applicants for this job.', 'danger');
      } finally {
        setIsLoadingApplicants(false);
      }
    };
    loadApplicants();
  }, [selectedJobId]);

  // Handle status update (Shortlist / Reject)
  const handleUpdateStatus = async (applicationId: number, studentName: string, newStatus: ApplicationStatus) => {
    setActionInProgressId(applicationId);
    try {
      const res = await applicationService.updateApplicationStatus(applicationId, newStatus);
      if (res.success) {
        // Update table immediately in state
        setApplicants((prev) =>
          prev.map((app) => (app.id === applicationId ? { ...app, status: newStatus } : app))
        );
        showNotification(`✓ ${studentName || 'Candidate'} has been marked as ${newStatus}.`, 'success');
      } else {
        showNotification(res.message || `Failed to update status to ${newStatus}.`, 'danger');
      }
    } catch (err: any) {
      console.error('[AdminApplicantsPage] Status update failed:', err);
      showNotification(err.message || 'Error communicating with backend.', 'danger');
    } finally {
      setActionInProgressId(null);
    }
  };

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'ACCEPTED':
        return <span className="badge-pill-green">✓ Accepted</span>;
      case 'SHORTLISTED':
        return <span className="badge-pill-yellow">⭐ Shortlisted</span>;
      case 'REJECTED':
        return <span className="badge-pill-red">✕ Rejected</span>;
      default:
        return <span className="badge-pill-lilac">⏳ Applied</span>;
    }
  };

  const selectedJob = jobs.find((j) => j.id === selectedJobId);

  return (
    <div className="container py-4">
      {/* Toast Notification */}
      {notification && (
        <div
          className={`alert alert-${notification.type} border-2 border-dark rounded-3 position-fixed top-0 start-50 translate-middle-x mt-4 shadow-lg`}
          style={{ zIndex: 1060, maxWidth: '90%' }}
        >
          <div className="d-flex align-items-center gap-2">
            <span>{notification.type === 'success' ? '✓' : '⚠️'}</span>
            <span className="fw-semibold small">{notification.message}</span>
          </div>
        </div>
      )}

      {/* Header */}
      <div className="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 pb-3 border-bottom border-2 border-dark">
        <div>
          <span className="badge-pill-yellow mb-2 d-inline-block">Placement Office Console</span>
          <h2 className="fw-bolder mb-0" style={{ color: '#0F4A37' }}>
            Job Applicant Review
          </h2>
          <p className="text-muted small mb-0">
            Review candidate eligibility, evaluate academic profiles, and shortlist or reject applicants
          </p>
        </div>
        <div className="mt-3 mt-md-0 d-flex gap-2">
          <Link to="/admin/dashboard" className="nexus-btn-outline text-decoration-none">
            ← Admin Dashboard
          </Link>
          <Link to="/admin/companies" className="nexus-btn-primary text-decoration-none">
            Manage Companies 🏢
          </Link>
        </div>
      </div>

      {/* Job Selector Bar */}
      <div className="nexus-card p-4 mb-4">
        <div className="row align-items-center g-3">
          <div className="col-md-6">
            <label className="form-label fw-bold small text-dark">Select Job Vacancy</label>
            <select
              className="form-select border-2 border-dark fw-bold"
              style={{ boxShadow: '2px 2px 0px #1E293B' }}
              value={selectedJobId || ''}
              onChange={(e) => setSelectedJobId(Number(e.target.value))}
              disabled={isLoadingJobs}
            >
              {jobs.map((j) => (
                <option key={j.id} value={j.id}>
                  {j.title} — {j.companyName} (₹{j.salaryPackage} LPA)
                </option>
              ))}
            </select>
          </div>

          {selectedJob && (
            <div className="col-md-6">
              <div className="p-3 bg-light rounded-3 border border-dark d-flex flex-wrap gap-2 justify-content-between align-items-center">
                <div>
                  <small className="text-muted fw-bold d-block">ELIGIBILITY CRITERIA</small>
                  <span className="small fw-bold text-dark">
                    Min {selectedJob.minCgpa} CGPA | {selectedJob.eligibleBranch}
                  </span>
                </div>
                <div>
                  <span className="badge-pill-green">
                    👥 {selectedJob.vacancies !== undefined ? selectedJob.vacancies : 5} Vacancies
                  </span>
                  <span className="badge-pill-yellow ms-1">
                    📅 {selectedJob.deadline}
                  </span>
                </div>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Applicants List Card */}
      <div className="nexus-card p-4">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <div>
            <h5 className="fw-bolder mb-0" style={{ color: '#0F4A37' }}>
              Applicants for: {selectedJob?.title || 'Selected Job'}
            </h5>
            <small className="text-muted">
              {applicants.length} candidate{applicants.length !== 1 ? 's' : ''} applied
            </small>
          </div>
          <button
            className="btn btn-outline-dark btn-sm rounded-pill fw-bold"
            onClick={() => setSelectedJobId(selectedJobId)}
            disabled={isLoadingApplicants}
          >
            {isLoadingApplicants ? 'Refreshing...' : '🔄 Refresh Applicants'}
          </button>
        </div>

        {isLoadingApplicants ? (
          <div className="text-center py-5">
            <div className="spinner-border text-success mb-2" role="status">
              <span className="visually-hidden">Loading...</span>
            </div>
            <div className="text-muted small">Loading applicant records from MySQL database...</div>
          </div>
        ) : applicants.length > 0 ? (
          <div className="table-responsive">
            <table className="table table-hover align-middle mb-0">
              <thead className="table-light border-bottom border-2 border-dark small">
                <tr>
                  <th>Student Name & Email</th>
                  <th>Roll Number</th>
                  <th>Branch</th>
                  <th>CGPA</th>
                  <th>Applied Date</th>
                  <th>Status</th>
                  <th className="text-end">Administrative Actions</th>
                </tr>
              </thead>
              <tbody>
                {applicants.map((app: any) => (
                  <tr key={app.id}>
                    <td>
                      <div className="fw-bold text-dark">{app.studentName || 'Student Candidate'}</div>
                      <small className="text-muted">{app.studentEmail || 'student@nexus.edu'}</small>
                    </td>
                    <td className="small fw-semibold">{app.studentRollNumber || 'CS202301'}</td>
                    <td className="small">{app.studentBranch || 'Computer Science & Engineering'}</td>
                    <td>
                      <span className="fw-bold text-dark">
                        {app.studentCgpa !== undefined ? app.studentCgpa : '8.50'}
                      </span>
                    </td>
                    <td className="small text-muted" style={{ whiteSpace: 'nowrap' }}>
                      {app.appliedDate ? app.appliedDate.substring(0, 16).replace('T', ' ') : 'Recently'}
                    </td>
                    <td>{getStatusBadge(app.status)}</td>
                    <td className="text-end">
                      <div className="btn-group btn-group-sm">
                        <button
                          type="button"
                          className="btn btn-outline-success fw-bold px-3"
                          disabled={actionInProgressId === app.id || app.status === 'SHORTLISTED'}
                          onClick={() => handleUpdateStatus(app.id, app.studentName, 'SHORTLISTED')}
                        >
                          {app.status === 'SHORTLISTED' ? '✓ Shortlisted' : 'Shortlist'}
                        </button>
                        <button
                          type="button"
                          className="btn btn-outline-danger fw-bold px-3 ms-1"
                          disabled={actionInProgressId === app.id || app.status === 'REJECTED'}
                          onClick={() => handleUpdateStatus(app.id, app.studentName, 'REJECTED')}
                        >
                          {app.status === 'REJECTED' ? '✕ Rejected' : 'Reject'}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="text-center py-5">
            <span className="fs-1">📋</span>
            <h6 className="fw-bold mt-2">No applications received yet</h6>
            <p className="text-muted small">
              Students meeting the eligibility criteria ({selectedJob?.minCgpa} CGPA, {selectedJob?.eligibleBranch}) will appear here once they apply.
            </p>
          </div>
        )}
      </div>
    </div>
  );
};
