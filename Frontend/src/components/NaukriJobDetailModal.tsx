import React from 'react';
import { NaukriJob } from '../types/NaukriJob';

interface NaukriJobDetailModalProps {
  job: NaukriJob | null;
  onClose: () => void;
}

export const NaukriJobDetailModal: React.FC<NaukriJobDetailModalProps> = ({ job, onClose }) => {
  if (!job) return null;

  const skills = job.keySkills
    ? job.keySkills
        .split(/[|,]/)
        .map((s) => s.trim())
        .filter((s) => s.length > 0)
    : [];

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
            <div style={{ minWidth: 0, flex: 1 }}>
              <div className="d-flex align-items-center gap-2 mb-2 flex-wrap">
                <span
                  className="badge bg-warning text-dark font-monospace px-2 py-1"
                  style={{ fontSize: '0.8rem', border: '1px solid #1E293B' }}
                >
                  Uniq ID: {job.uniqId}
                </span>
                {job.crawlTimestamp && (
                  <span className="small text-light opacity-75">
                    Indexed: {job.crawlTimestamp}
                  </span>
                )}
              </div>
              <h4 className="modal-title fw-bold text-white mb-0" style={{ lineHeight: 1.3 }}>
                {job.jobTitle || 'Job Details'}
              </h4>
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
            {/* Quick Meta Pills */}
            <div className="d-flex flex-wrap gap-2 mb-4">
              <span className="badge-pill-yellow fw-bold">
                💰 {job.jobSalary || 'Salary Not Disclosed'}
              </span>
              <span className="badge-pill-green">
                📍 {job.location || 'Location Not Specified'}
              </span>
              <span className="badge-pill-lilac">
                💼 {job.jobExperienceRequired || 'Experience N/A'}
              </span>
              {job.roleCategory && (
                <span className="badge-pill-green">
                  🎯 {job.roleCategory}
                </span>
              )}
            </div>

            {/* Role & Functional Area Details */}
            <div className="card p-3 mb-4 bg-light border-2" style={{ borderColor: '#E2E8F0', borderRadius: '12px' }}>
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
                  <div className="fw-semibold text-dark">{job.industry || 'Not Specified'}</div>
                </div>
                <div className="col-sm-6">
                  <div className="small text-muted">Functional Area</div>
                  <div className="fw-semibold text-dark">{job.functionalArea || 'Not Specified'}</div>
                </div>
              </div>
            </div>

            {/* Key Skills */}
            <div className="mb-4">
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

            {/* Live Database Note */}
            <div className="alert alert-light border border-2 p-3 d-flex align-items-center gap-2 mb-0" style={{ borderRadius: '10px' }}>
              <span style={{ fontSize: '1.3rem' }}>✓</span>
              <span className="small text-muted">
                This listing was retrieved directly from the live MySQL <strong>naukri_jobs</strong> dataset via Spring Boot JDBC.
              </span>
            </div>
          </div>

          {/* Footer */}
          <div className="modal-footer p-3 bg-light border-top border-2" style={{ borderColor: '#E2E8F0' }}>
            <button
              type="button"
              className="nexus-btn-outline px-4 py-2"
              onClick={onClose}
            >
              Close
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
