import React from 'react';
import { NaukriJob } from '../types/NaukriJob';

interface NaukriJobCardProps {
  job: NaukriJob;
  onViewDetails: (job: NaukriJob) => void;
}

export const NaukriJobCard: React.FC<NaukriJobCardProps> = ({ job, onViewDetails }) => {
  // Parse skills separated by pipe or comma
  const skillsList = job.keySkills
    ? job.keySkills
        .split(/[|,]/)
        .map((s) => s.trim())
        .filter((s) => s.length > 0 && s.length < 35)
        .slice(0, 4)
    : [];

  return (
    <div className="col-12 col-md-6 col-lg-4 mb-4" style={{ minWidth: 0 }}>
      <div
        className="nexus-card h-100 p-4 d-flex flex-column justify-content-between"
        style={{
          minWidth: 0,
          cursor: 'pointer',
          transition: 'transform 0.15s ease, box-shadow 0.15s ease'
        }}
        onClick={() => onViewDetails(job)}
      >
        <div style={{ minWidth: 0 }}>
          {/* Top Badges: Experience and Salary */}
          <div className="d-flex justify-content-between align-items-start mb-3 flex-wrap gap-2">
            <span className="badge-pill-lilac text-truncate" title={job.jobExperienceRequired || 'Experience Not Specified'}>
              💼 {job.jobExperienceRequired || 'Experience N/A'}
            </span>
            <span className="badge-pill-yellow fw-bold text-truncate" title={job.jobSalary || 'Not Disclosed'}>
              💰 {job.jobSalary && job.jobSalary.trim() !== '' ? job.jobSalary : 'Not Disclosed'}
            </span>
          </div>

          {/* Job Title */}
          <h5
            className="fw-bold mb-2 text-dark"
            style={{
              minHeight: '2.8rem',
              overflowWrap: 'break-word',
              wordBreak: 'break-word',
              lineHeight: 1.3
            }}
            title={job.jobTitle}
          >
            {job.jobTitle || 'Untitled Position'}
          </h5>

          {/* Role Category / Industry */}
          <div className="d-flex align-items-center gap-2 mb-3">
            {job.roleCategory && job.roleCategory.trim() !== '' && (
              <span className="badge-pill-green text-truncate" style={{ maxWidth: '100%' }} title={job.roleCategory}>
                🎯 {job.roleCategory.length > 30 ? job.roleCategory.substring(0, 30) + '...' : job.roleCategory}
              </span>
            )}
          </div>

          {/* Meta Information: Location & Functional Area */}
          <div className="d-flex flex-wrap gap-2 mb-3">
            <span className="badge-pill-green text-truncate" title={job.location || 'Location Not Specified'}>
              📍 {job.location && job.location.trim() !== '' ? job.location : 'Location N/A'}
            </span>
            {job.role && job.role.trim() !== '' && (
              <span className="badge-pill-lilac text-truncate" title={job.role}>
                👤 {job.role.length > 25 ? job.role.substring(0, 25) + '...' : job.role}
              </span>
            )}
          </div>

          {/* Key Skills Tags */}
          {skillsList.length > 0 && (
            <div className="mb-3">
              <div className="d-flex flex-wrap gap-1">
                {skillsList.map((skill, idx) => (
                  <span
                    key={idx}
                    className="badge bg-light text-dark border px-2 py-1 rounded-pill"
                    style={{ fontSize: '0.75rem', fontWeight: 600, whiteSpace: 'nowrap' }}
                  >
                    #{skill}
                  </span>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Card Footer */}
        <div className="pt-3 border-top border-2 border-light d-flex justify-content-between align-items-center flex-wrap gap-2 mt-auto">
          <span className="small text-muted font-monospace" style={{ fontSize: '0.75rem' }}>
            ID: {job.uniqId ? job.uniqId.substring(0, 8) + '...' : 'N/A'}
          </span>
          <button
            className="nexus-btn-primary py-1 px-3 small flex-shrink-0"
            style={{ fontSize: '0.85rem' }}
            onClick={(e) => {
              e.stopPropagation();
              onViewDetails(job);
            }}
          >
            View Details ↗
          </button>
        </div>
      </div>
    </div>
  );
};
