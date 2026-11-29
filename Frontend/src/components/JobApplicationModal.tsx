import React, { useEffect } from 'react';
import { Job } from '../types/Job';
import { AuthUser } from '../types/AuthUser';

interface JobApplicationModalProps {
  job: Job | null;
  student: AuthUser;
  isOpen: boolean;
  onClose: () => void;
  onApply: (job: Job) => void;
  isApplying: boolean;
  feedback: { type: 'success' | 'danger' | 'warning'; message: string } | null;
}

/**
 * Formats dates like "2026 -12-15", "2026-12-15", or ISO strings into "DD MMM YYYY" (e.g. "15 Dec 2026").
 */
export const formatDeadline = (rawDate?: string): string => {
  if (!rawDate) return 'N/A';
  const cleaned = rawDate.replace(/\s+/g, '');
  const ymdMatch = cleaned.match(/^(\d{4})-(\d{1,2})-(\d{1,2})/);
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

  if (ymdMatch) {
    const year = ymdMatch[1];
    const monthIdx = parseInt(ymdMatch[2], 10) - 1;
    const day = String(parseInt(ymdMatch[3], 10)).padStart(2, '0');
    if (monthIdx >= 0 && monthIdx < 12) {
      return `${day} ${months[monthIdx]} ${year}`;
    }
  }

  const d = new Date(cleaned);
  if (!isNaN(d.getTime())) {
    const day = String(d.getDate()).padStart(2, '0');
    return `${day} ${months[d.getMonth()]} ${d.getFullYear()}`;
  }

  return rawDate;
};

export const JobApplicationModal: React.FC<JobApplicationModalProps> = ({
  job,
  student,
  isOpen,
  onClose,
  onApply,
  isApplying,
  feedback
}) => {
  // Lock body scroll and handle Escape key
  useEffect(() => {
    if (!isOpen) return;

    const originalOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose();
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => {
      document.body.style.overflow = originalOverflow;
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [isOpen, onClose]);

  if (!isOpen || !job) return null;

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="job-application-modal-title"
      style={{
        position: 'fixed',
        inset: 0,
        backgroundColor: 'rgba(15, 23, 42, 0.75)',
        backdropFilter: 'blur(3px)',
        WebkitBackdropFilter: 'blur(3px)',
        zIndex: 1050,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '1rem',
        overflowY: 'auto'
      }}
      onClick={onClose}
    >
      <div
        className="modal-content"
        style={{
          width: '100%',
          maxWidth: '740px',
          maxHeight: '88vh',
          backgroundColor: '#FFFFFF',
          borderRadius: '16px',
          border: '3px solid #1E293B',
          boxShadow: '8px 8px 0px #1E293B',
          display: 'flex',
          flexDirection: 'column',
          overflow: 'hidden'
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* MODAL HEADER */}
        <div
          className="modal-header d-flex justify-content-between align-items-start"
          style={{
            backgroundColor: '#FEE054',
            borderBottom: '3px solid #1E293B',
            padding: '1.25rem 1.5rem',
            flexShrink: 0
          }}
        >
          <div style={{ minWidth: 0, flex: 1, paddingRight: '1rem' }}>
            <div className="d-flex align-items-center gap-2 mb-1 flex-wrap">
              <span className="badge-pill-green">{job.jobType || 'FULL TIME'}</span>
              <span className="badge-pill-lilac">ID #{job.id}</span>
            </div>
            <h4
              id="job-application-modal-title"
              className="fw-bolder text-dark mb-1"
              style={{
                fontSize: '1.35rem',
                lineHeight: 1.3,
                wordBreak: 'break-word'
              }}
            >
              {job.title}
            </h4>
            <div className="fw-bold text-dark opacity-75 small">
              🏢 {job.companyName || 'Placement Partner'}
            </div>
          </div>
          <button
            type="button"
            className="btn-close"
            onClick={onClose}
            aria-label="Close"
            style={{
              padding: '0.5rem',
              marginTop: '0.1rem',
              cursor: 'pointer'
            }}
          ></button>
        </div>

        {/* MODAL BODY (Internal Vertical Scroll) */}
        <div
          className="modal-body"
          style={{
            padding: '1.5rem',
            overflowY: 'auto',
            flex: 1
          }}
        >
          {/* Feedback Alert */}
          {feedback && (
            <div
              className={`alert alert-${feedback.type === 'danger' ? 'danger' : feedback.type === 'warning' ? 'warning' : 'success'} border-2 border-dark rounded-3 mb-4 d-flex align-items-center gap-2`}
              style={{ boxShadow: '3px 3px 0px #1E293B' }}
            >
              <span style={{ fontSize: '1.2rem', lineHeight: 1 }}>
                {feedback.type === 'success' ? '✓' : feedback.type === 'warning' ? '⚠️' : '❌'}
              </span>
              <div className="fw-semibold small" style={{ wordBreak: 'break-word' }}>
                {feedback.message}
              </div>
            </div>
          )}

          {/* 4 INFO CARDS - Responsive Grid */}
          <div
            style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fit, minmax(135px, 1fr))',
              gap: '12px',
              marginBottom: '1.5rem'
            }}
          >
            {/* Card 1: Package */}
            <div
              style={{
                backgroundColor: '#F8FAFC',
                border: '2px solid #1E293B',
                borderRadius: '12px',
                padding: '12px 8px',
                textAlign: 'center',
                boxShadow: '2px 2px 0px #1E293B',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'center',
                alignItems: 'center',
                minHeight: '80px'
              }}
            >
              <small
                style={{
                  fontSize: '0.72rem',
                  fontWeight: 700,
                  color: '#64748B',
                  letterSpacing: '0.5px',
                  marginBottom: '4px'
                }}
              >
                PACKAGE
              </small>
              <span
                className="text-dark"
                style={{
                  fontWeight: 800,
                  fontSize: '1.05rem',
                  whiteSpace: 'nowrap'
                }}
              >
                ₹{job.salaryPackage.toFixed(2)} LPA
              </span>
            </div>

            {/* Card 2: Min CGPA */}
            <div
              style={{
                backgroundColor: '#F8FAFC',
                border: '2px solid #1E293B',
                borderRadius: '12px',
                padding: '12px 8px',
                textAlign: 'center',
                boxShadow: '2px 2px 0px #1E293B',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'center',
                alignItems: 'center',
                minHeight: '80px'
              }}
            >
              <small
                style={{
                  fontSize: '0.72rem',
                  fontWeight: 700,
                  color: '#64748B',
                  letterSpacing: '0.5px',
                  marginBottom: '4px'
                }}
              >
                MIN CGPA
              </small>
              <span
                className="text-dark"
                style={{
                  fontWeight: 800,
                  fontSize: '1.05rem',
                  whiteSpace: 'nowrap'
                }}
              >
                {job.minCgpa} CGPA
              </span>
            </div>

            {/* Card 3: Openings */}
            <div
              style={{
                backgroundColor: '#F8FAFC',
                border: '2px solid #1E293B',
                borderRadius: '12px',
                padding: '12px 8px',
                textAlign: 'center',
                boxShadow: '2px 2px 0px #1E293B',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'center',
                alignItems: 'center',
                minHeight: '80px'
              }}
            >
              <small
                style={{
                  fontSize: '0.72rem',
                  fontWeight: 700,
                  color: '#64748B',
                  letterSpacing: '0.5px',
                  marginBottom: '4px'
                }}
              >
                OPENINGS
              </small>
              <span
                style={{
                  fontWeight: 800,
                  fontSize: '1.05rem',
                  color: '#0F4A37',
                  whiteSpace: 'nowrap',
                  display: 'inline-block'
                }}
              >
                {job.vacancies !== undefined ? job.vacancies : 5} Vacancies
              </span>
            </div>

            {/* Card 4: Deadline */}
            <div
              style={{
                backgroundColor: '#F8FAFC',
                border: '2px solid #1E293B',
                borderRadius: '12px',
                padding: '12px 8px',
                textAlign: 'center',
                boxShadow: '2px 2px 0px #1E293B',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'center',
                alignItems: 'center',
                minHeight: '80px'
              }}
            >
              <small
                style={{
                  fontSize: '0.72rem',
                  fontWeight: 700,
                  color: '#64748B',
                  letterSpacing: '0.5px',
                  marginBottom: '4px'
                }}
              >
                DEADLINE
              </small>
              <span
                style={{
                  fontWeight: 800,
                  fontSize: '1.02rem',
                  color: '#DC2626',
                  whiteSpace: 'nowrap',
                  display: 'inline-block'
                }}
              >
                {formatDeadline(job.deadline)}
              </span>
            </div>
          </div>

          {/* Job Description */}
          <div className="mb-4">
            <h6 className="fw-bold text-dark mb-2">📋 Job Description</h6>
            <div
              className="text-secondary small p-3 rounded-3"
              style={{
                backgroundColor: '#F8FAFC',
                border: '1px solid #E2E8F0',
                lineHeight: 1.6,
                wordBreak: 'break-word',
                whiteSpace: 'pre-line'
              }}
            >
              {job.description}
            </div>
          </div>

          {/* Eligibility & Location Badges */}
          <div className="mb-4">
            <h6 className="fw-bold text-dark mb-2">🎯 Eligibility & Location</h6>
            <div className="d-flex flex-wrap gap-2">
              <span className="badge-pill-green">📍 Location: {job.location}</span>
              <span className="badge-pill-yellow">🎓 Eligible: {job.eligibleBranch}</span>
              <span className="badge-pill-lilac">📊 Min CGPA: {job.minCgpa}</span>
              <span className="badge-pill-green">👥 Vacancies: {job.vacancies !== undefined ? job.vacancies : 5}</span>
            </div>
          </div>

          {/* "Applying As" Logged-in Student Section */}
          <div>
            <h6 className="fw-bold text-dark mb-2">👤 Candidate Verification</h6>
            {!student.studentId || student.studentId === 0 ? (
              <div
                className="p-3 rounded-3 border border-2 border-dark d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-3"
                style={{ backgroundColor: '#FEF3C7', boxShadow: '3px 3px 0px #1E293B' }}
              >
                <div>
                  <div className="fw-bold text-dark">🔐 Student Authentication Required</div>
                  <small className="text-secondary">
                    Please log in to your NEXUS student account to verify your academic eligibility and submit an application for this placement opportunity.
                  </small>
                </div>
                <a
                  href="/login"
                  className="nexus-btn-primary py-2 px-3 small text-decoration-none text-center flex-shrink-0"
                >
                  Log In to Apply ↗
                </a>
              </div>
            ) : student.role === 'ADMIN' ? (
              <div
                className="p-3 rounded-3 border border-2 border-dark"
                style={{ backgroundColor: '#FEE2E2', boxShadow: '3px 3px 0px #1E293B' }}
              >
                <div className="fw-bold text-danger">⚠️ Administrative Account Active</div>
                <small className="text-dark">
                  Logged in as Administrator ({student.name}). Job applications can only be submitted by verified student accounts.
                </small>
              </div>
            ) : (
              <div
                className="p-3 rounded-3 border border-2 border-dark"
                style={{
                  backgroundColor: '#F1F5F9',
                  boxShadow: '3px 3px 0px #1E293B'
                }}
              >
                <div className="d-flex align-items-center gap-3">
                  <div
                    className="rounded-circle bg-warning border border-2 border-dark d-flex align-items-center justify-content-center fw-bold"
                    style={{
                      width: '42px',
                      height: '42px',
                      fontSize: '1.2rem',
                      flexShrink: 0
                    }}
                  >
                    🎓
                  </div>
                  <div style={{ minWidth: 0, flex: 1 }}>
                    <div className="fw-bolder text-dark mb-1" style={{ fontSize: '0.95rem' }}>
                      Applying as: {student.name || 'Enrolled Student'}
                    </div>
                    <div className="text-muted small d-flex flex-wrap gap-2">
                      {student.rollNumber && (
                        <span>
                          <strong>Roll No:</strong> {student.rollNumber}
                        </span>
                      )}
                      {student.branch && (
                        <span>
                          • <strong>Branch:</strong> {student.branch}
                        </span>
                      )}
                      {student.cgpa !== undefined && (
                        <span>
                          • <strong>CGPA:</strong> {student.cgpa}
                        </span>
                      )}
                      {student.email && (
                        <span>
                          • <strong>Email:</strong> {student.email}
                        </span>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>

        {/* STICKY FOOTER */}
        <div
          className="modal-footer d-flex justify-content-between align-items-center"
          style={{
            backgroundColor: '#F8FAFC',
            borderTop: '2px solid #1E293B',
            padding: '1rem 1.5rem',
            flexShrink: 0
          }}
        >
          <button
            type="button"
            className="btn btn-outline-dark rounded-pill px-4 fw-bold"
            onClick={onClose}
          >
            Close
          </button>
          <button
            type="button"
            className="nexus-btn-primary px-4 py-2 d-flex align-items-center gap-2"
            disabled={
              isApplying ||
              feedback?.type === 'success' ||
              !student.studentId ||
              student.studentId === 0 ||
              student.role === 'ADMIN'
            }
            onClick={() => onApply(job)}
          >
            {isApplying ? (
              <>
                <span
                  className="spinner-border spinner-border-sm"
                  role="status"
                  aria-hidden="true"
                ></span>
                <span>Submitting Application...</span>
              </>
            ) : feedback?.type === 'success' ? (
              <span>✓ Applied</span>
            ) : !student.studentId || student.studentId === 0 ? (
              <span>Sign In to Apply</span>
            ) : student.role === 'ADMIN' ? (
              <span>Admin Account</span>
            ) : (
              <span>Submit Application 🚀</span>
            )}
          </button>
        </div>
      </div>
    </div>
  );
};
