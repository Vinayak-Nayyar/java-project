import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth, DEFAULT_MOCK_STUDENT } from '../context/AuthContext';
import { applicationService } from '../services/applicationService';
import { Application } from '../types/Application';

export const MyApplicationsPage: React.FC = () => {
  const { user } = useAuth();
  const currentStudent = (user && user.role === 'STUDENT') ? user : DEFAULT_MOCK_STUDENT;

  const [applications, setApplications] = useState<Application[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [fetchError, setFetchError] = useState<string | null>(null);

  const loadApplications = async () => {
    setIsLoading(true);
    setFetchError(null);
    try {
      const studentId = currentStudent.id || 3;
      const data = await applicationService.getStudentApplications(studentId);
      setApplications(data);
    } catch (err: any) {
      console.error('[MyApplicationsPage] Error loading applications:', err);
      setFetchError(err.message || 'Failed to retrieve applications from backend.');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    loadApplications();
  }, [currentStudent.id]);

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

  return (
    <div className="container py-4">
      {/* Header */}
      <div className="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 pb-3 border-bottom border-2 border-dark">
        <div>
          <span className="badge-pill-yellow mb-2 d-inline-block">Student Placement Portal</span>
          <h2 className="fw-bolder mb-0" style={{ color: '#0F4A37' }}>
            My Job Applications
          </h2>
          <p className="text-muted small mb-0">
            Real-time tracking of positions submitted across verified campus recruitment partners
          </p>
        </div>
        <div className="mt-3 mt-md-0 d-flex gap-2">
          <Link to="/student/jobs" className="nexus-btn-primary text-decoration-none">
            Browse More Jobs ↗
          </Link>
          <button
            className="btn btn-outline-dark rounded-pill fw-bold btn-sm px-3"
            onClick={loadApplications}
            disabled={isLoading}
          >
            {isLoading ? 'Refreshing...' : '🔄 Refresh Status'}
          </button>
        </div>
      </div>

      {/* Error banner */}
      {fetchError && (
        <div className="alert alert-warning border-2 border-dark rounded-3 mb-4">
          <strong>Backend Notice:</strong> {fetchError}
        </div>
      )}

      {/* Overview Stat Cards */}
      <div className="row mb-4 g-3">
        <div className="col-sm-6 col-md-3">
          <div className="p-3 bg-white rounded-4 border border-2 border-dark" style={{ boxShadow: '3px 3px 0px #1E293B' }}>
            <span className="small text-muted fw-bold">TOTAL SUBMITTED</span>
            <h3 className="fw-bolder mt-1 text-dark">{applications.length}</h3>
            <span className="badge-pill-lilac small">All Applications</span>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="p-3 bg-white rounded-4 border border-2 border-dark" style={{ boxShadow: '3px 3px 0px #1E293B' }}>
            <span className="small text-muted fw-bold">UNDER REVIEW</span>
            <h3 className="fw-bolder mt-1 text-dark">
              {applications.filter((a) => a.status === 'APPLIED').length}
            </h3>
            <span className="badge-pill-lilac small">Preliminary Screening</span>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="p-3 bg-white rounded-4 border border-2 border-dark" style={{ boxShadow: '3px 3px 0px #1E293B' }}>
            <span className="small text-muted fw-bold">SHORTLISTED</span>
            <h3 className="fw-bolder mt-1 text-dark">
              {applications.filter((a) => a.status === 'SHORTLISTED').length}
            </h3>
            <span className="badge-pill-yellow small">Technical Interview</span>
          </div>
        </div>
        <div className="col-sm-6 col-md-3">
          <div className="p-3 bg-white rounded-4 border border-2 border-dark" style={{ boxShadow: '3px 3px 0px #1E293B' }}>
            <span className="small text-muted fw-bold">OFFERS / ACCEPTED</span>
            <h3 className="fw-bolder mt-1 text-dark">
              {applications.filter((a) => a.status === 'ACCEPTED').length}
            </h3>
            <span className="badge-pill-green small">Offer Extended</span>
          </div>
        </div>
      </div>

      {/* Applications Table Card */}
      <div className="nexus-card p-4">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h5 className="fw-bolder mb-0" style={{ color: '#0F4A37' }}>
            Application History
          </h5>
          <span className="small text-muted">{applications.length} Records</span>
        </div>

        {isLoading ? (
          <div className="text-center py-5">
            <div className="spinner-border text-success mb-2" role="status">
              <span className="visually-hidden">Loading...</span>
            </div>
            <div className="text-muted small">Loading applications from MySQL database...</div>
          </div>
        ) : applications.length > 0 ? (
          <div className="table-responsive">
            <table className="table table-hover align-middle mb-0">
              <thead className="table-light border-bottom border-2 border-dark small">
                <tr>
                  <th>Job Title & Company</th>
                  <th>Salary Package</th>
                  <th>Applied Date</th>
                  <th>Status</th>
                  <th>Remarks / Evaluation</th>
                </tr>
              </thead>
              <tbody>
                {applications.map((app) => (
                  <tr key={app.id}>
                    <td style={{ minWidth: '180px' }}>
                      <div className="fw-bold text-dark text-break-word">{app.jobTitle || `Job #${app.jobId}`}</div>
                      <small className="text-muted text-break-word">🏢 {app.companyName || 'Corporate Partner'}</small>
                    </td>
                    <td style={{ whiteSpace: 'nowrap' }}>
                      <span className="fw-bold text-dark">
                        {app.salaryPackage ? `₹${Number(app.salaryPackage).toFixed(2)} LPA` : 'Competitive'}
                      </span>
                    </td>
                    <td className="small text-muted" style={{ whiteSpace: 'nowrap' }}>
                      {app.appliedDate ? app.appliedDate.substring(0, 16).replace('T', ' ') : 'Recently'}
                    </td>
                    <td>{getStatusBadge(app.status)}</td>
                    <td className="small text-muted" style={{ maxWidth: '280px' }}>
                      {app.remarks || (
                        app.status === 'APPLIED' ? 'Resume under committee review.' :
                        app.status === 'SHORTLISTED' ? 'Selected for technical interview rounds.' :
                        app.status === 'REJECTED' ? 'Position requirements did not match criteria.' :
                        'Congratulations on your placement offer!'
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="text-center py-5">
            <span className="fs-1">📄</span>
            <h6 className="fw-bold mt-2">No applications submitted yet</h6>
            <p className="text-muted small mb-3">Explore open recruitment drives and submit your first application.</p>
            <Link to="/student/jobs" className="nexus-btn-primary text-decoration-none">
              Explore Campus Openings ↗
            </Link>
          </div>
        )}
      </div>
    </div>
  );
};
