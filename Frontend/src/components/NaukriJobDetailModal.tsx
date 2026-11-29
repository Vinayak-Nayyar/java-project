import React, { useState } from 'react';
import { NaukriJob } from '../types/NaukriJob';

interface NaukriJobDetailModalProps {
  job: NaukriJob | null;
  onClose: () => void;
}

export const NaukriJobDetailModal: React.FC<NaukriJobDetailModalProps> = ({ job, onClose }) => {
  const [applyNotice, setApplyNotice] = useState<string | null>(null);

  if (!job) return null;

  const skills = job.keySkills
    ? job.keySkills
        .split(/[|,]/)
        .map((s) => s.trim())
        .filter((s) => s.length > 0)
    : [];

  // Derive readable company or hiring organization
  const getCompanyName = (): string => {
    if (job.industry) {
      const parts = job.industry.split(/[,.-]/);
      const first = parts[0].trim();
      if (first.length > 2 && first.length < 50 && !first.toLowerCase().includes('http')) {
        return first;
      }
    }
    if (job.roleCategory && job.roleCategory.length > 2 && job.roleCategory.length < 40 && !job.roleCategory.toLowerCase().includes('http')) {
      return `${job.roleCategory} Partner`;
    }
    return 'Corporate Hiring Partner';
  };

  // Inspect listing for an authentic external application URL
  const extractApplicationUrl = (): string | null => {
    const combined = `${job.industry || ''} ${job.functionalArea || ''} ${job.role || ''} ${job.roleCategory || ''}`;
    const urlMatch = combined.match(/https?:\/\/[^\s,;"'<>]+/i);
    return urlMatch ? urlMatch[0] : null;
  };

  const handleApplyClick = () => {
    const externalUrl = extractApplicationUrl();
    if (externalUrl) {
      window.open(externalUrl, '_blank', 'noopener,noreferrer');
    } else {
      setApplyNotice('An application link is not available for this listing.');
    }
  };

  return (
    <div
      className="modal show d-block"
      style={{ backgroundColor: 'rgba(30, 41, 59, 0.7)', zIndex: 1060 }}
      tabIndex={-1}
      onClick={onClose}
    >
      <div
        className="modal-dialog modal-dialog-centered modal-lg"
        onClick={(e) => e.stopPropagation()}
      >
        <div
          className="modal-content"
          style={{
            border: '3px solid #1E293B',
            borderRadius: '16px',
            boxShadow: '6px 6px 0px #1E293B',
            backgroundColor: '#FFFFFF',
            overflow: 'hidden'
          }}
        >
          {/* Header */}
          <div
            className="modal-header p-4"
            style={{
              backgroundColor: '#0F4A37',
              color: '#FFFFFF',
              borderBottom: '3px solid #1E293B'
            }}
          >
            <div style={{ minWidth: 0, flex: 1, paddingRight: '1rem' }}>
              <div className="d-flex align-items-center gap-2 mb-2 flex-wrap">
                <span
                  className="badge bg-warning text-dark px-2 py-1 fw-bold"
                  style={{ fontSize: '0.8rem', border: '1px solid #1E293B', borderRadius: '6px' }}
                >
                  {job.roleCategory || 'Industry Vacancy'}
                </span>
                <span
                  className="badge px-2 py-1 text-white"
                  style={{ backgroundColor: 'rgba(255,255,255,0.2)', fontSize: '0.8rem', borderRadius: '6px' }}
                >
                  Full Time / Permanent
                </span>
              </div>
              <h4 className="modal-title fw-bold text-white mb-1" style={{ lineHeight: 1.3 }}>
                {job.jobTitle || 'Job Opportunity'}
              </h4>
              <div className="small text-light opacity-90 fw-semibold">
                🏢 {getCompanyName()}
              </div>
            </div>
            <button
              type="button"
              className="btn-close btn-close-white"
              aria-label="Close"
              onClick={onClose}
            ></button>
          </div>

          {/* Body */}
          <div className="modal-body p-4" style={{ maxHeight: '70vh', overflowY: 'auto' }}>
            {/* Notice banner when no link is available */}
            {applyNotice && (
              <div
                className="alert alert-warning border border-2 border-dark rounded-3 p-3 mb-4 d-flex align-items-start gap-3"
                style={{ boxShadow: '2px 2px 0px #1E293B' }}
              >
                <span style={{ fontSize: '1.3rem', lineHeight: 1 }}>ℹ️</span>
                <div>
                  <div className="fw-bold text-dark">{applyNotice}</div>
                  <div className="small text-secondary mt-1">
                    This vacancy was indexed from public industry listings and does not currently host an online application URL through the NEXUS portal.
                  </div>
                </div>
              </div>
            )}

            {/* Quick Meta Pills */}
            <div className="d-flex flex-wrap gap-2 mb-4">
              <span className="badge-pill-yellow fw-bold">
                💰 Salary: {job.jobSalary || 'Not Disclosed'}
              </span>
              <span className="badge-pill-green">
                📍 Location: {job.location || 'Pan India'}
              </span>
              <span className="badge-pill-lilac">
                💼 Experience: {job.jobExperienceRequired || 'Experience Not Specified'}
              </span>
              <span className="badge-pill-green">
                📅 Deadline: Open until filled
              </span>
            </div>

            {/* Job Description & Overview */}
            <div className="mb-4">
              <h6 className="fw-bold text-dark mb-2">📋 Job Description</h6>
              <div
                className="p-3 bg-light rounded-3 border"
                style={{
                  borderColor: '#E2E8F0',
                  lineHeight: 1.6,
                  fontSize: '0.9rem',
                  color: '#334155'
                }}
              >
                <p className="mb-2">
                  We are actively seeking candidates for the position of <strong>{job.role || job.jobTitle}</strong>.
                  This role operates within the <strong>{job.functionalArea || job.industry || 'Technology & Services'}</strong> functional domain.
                </p>
                <p className="mb-0">
                  Applicants are expected to demonstrate approximately <strong>{job.jobExperienceRequired || 'relevant'}</strong> of professional background and expertise in core technologies and domain best practices.
                </p>
              </div>
            </div>

            {/* Role & Functional Area Details */}
            <div
              className="card p-3 mb-4 bg-light border-2"
              style={{ borderColor: '#E2E8F0', borderRadius: '12px' }}
            >
              <h6 className="fw-bold text-dark mb-3">🏢 Position & Classification</h6>
              <div className="row g-3">
                <div className="col-sm-6">
                  <div className="small text-muted">Role Designation</div>
                  <div className="fw-semibold text-dark">{job.role || 'Not Specified'}</div>
                </div>
                <div className="col-sm-6">
                  <div className="small text-muted">Role Category</div>
                  <div className="fw-semibold text-dark">{job.roleCategory || 'General'}</div>
                </div>
                <div className="col-sm-6">
                  <div className="small text-muted">Industry</div>
                  <div className="fw-semibold text-dark">{job.industry || 'Information Technology & Services'}</div>
                </div>
                <div className="col-sm-6">
                  <div className="small text-muted">Functional Area</div>
                  <div className="fw-semibold text-dark">{job.functionalArea || 'Engineering / Operations'}</div>
                </div>
              </div>
            </div>

            {/* Key Skills */}
            <div>
              <h6 className="fw-bold text-dark mb-2">⚡ Required Key Skills</h6>
              {skills.length > 0 ? (
                <div className="d-flex flex-wrap gap-2">
                  {skills.map((skill, idx) => (
                    <span
                      key={idx}
                      className="badge bg-white text-dark border-2 border px-3 py-2 rounded-pill shadow-sm"
                      style={{ fontSize: '0.85rem', borderColor: '#1E293B', fontWeight: 600 }}
                    >
                      {skill}
                    </span>
                  ))}
                </div>
              ) : (
                <p className="text-muted small">No specific skill keywords parsed for this listing.</p>
              )}
            </div>
          </div>

          {/* Footer */}
          <div
            className="modal-footer p-3 bg-light border-top border-2 d-flex justify-content-between align-items-center"
            style={{ borderColor: '#E2E8F0' }}
          >
            <button
              type="button"
              className="nexus-btn-outline px-4 py-2"
              onClick={onClose}
            >
              Close
            </button>
            <button
              type="button"
              className="nexus-btn-primary px-4 py-2 d-flex align-items-center gap-2"
              onClick={handleApplyClick}
            >
              Apply Now ↗
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
