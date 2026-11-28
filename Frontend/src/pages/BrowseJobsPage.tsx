import React, { useState, useEffect, useCallback } from 'react';
import { jobService } from '../services/jobService';
import { applicationService } from '../services/applicationService';
import { useAuth, DEFAULT_MOCK_STUDENT } from '../context/AuthContext';
import { JobCard } from '../components/JobCard';
import { JobApplicationModal } from '../components/JobApplicationModal';
import { Job } from '../types/Job';

export const BrowseJobsPage: React.FC = () => {
  const { user } = useAuth();
  const currentStudent = (user && user.role === 'STUDENT') ? user : DEFAULT_MOCK_STUDENT;

  const [jobs, setJobs] = useState<Job[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [fetchError, setFetchError] = useState<string | null>(null);

  const [searchTerm, setSearchTerm] = useState('');
  const [selectedBranch, setSelectedBranch] = useState('ALL');
  const [activeCategory, setActiveCategory] = useState<string | null>(null);
  const [sortBy, setSortBy] = useState<'default' | 'deadline' | 'package'>('default');
  const [eligibleOnly, setEligibleOnly] = useState<boolean>(false);

  // Job Details & Apply Modal State
  const [selectedJob, setSelectedJob] = useState<Job | null>(null);
  const [isApplying, setIsApplying] = useState<boolean>(false);
  const [modalFeedback, setModalFeedback] = useState<{ type: 'success' | 'danger' | 'warning'; message: string } | null>(null);

  // Toast Notification
  const [toastMessage, setToastMessage] = useState<{ type: 'success' | 'danger' | 'warning'; text: string } | null>(null);

  const showToast = (text: string, type: 'success' | 'danger' | 'warning' = 'success') => {
    setToastMessage({ type, text });
    setTimeout(() => setToastMessage(null), 5000);
  };

  const fetchJobs = useCallback(async () => {
    setIsLoading(true);
    setFetchError(null);
    try {
      if (eligibleOnly) {
        // Fetch only eligible jobs for student
        const studentId = currentStudent.id || 3;
        const data = await jobService.getEligibleJobs(studentId);
        let filtered = data;
        if (searchTerm) {
          const q = searchTerm.toLowerCase();
          filtered = filtered.filter(
            (j) => j.title.toLowerCase().includes(q) || j.companyName?.toLowerCase().includes(q) || j.location.toLowerCase().includes(q)
          );
        }
        if (sortBy === 'deadline') {
          filtered.sort((a, b) => new Date(a.deadline).getTime() - new Date(b.deadline).getTime());
        } else if (sortBy === 'package') {
          filtered.sort((a, b) => b.salaryPackage - a.salaryPackage);
        }
        setJobs(filtered);
      } else {
        const data = await jobService.getJobs({
          search: searchTerm,
          branch: selectedBranch,
          category: activeCategory || undefined,
          sortBy: sortBy !== 'default' ? sortBy : undefined
        });
        setJobs(data);
      }
    } catch (err: any) {
      console.error('[BrowseJobsPage] Error loading jobs:', err);
      setFetchError(err.message || 'Failed to load jobs from Spring Boot backend.');
    } finally {
      setIsLoading(false);
    }
  }, [searchTerm, selectedBranch, activeCategory, sortBy, eligibleOnly, currentStudent.id]);

  useEffect(() => {
    fetchJobs();
  }, [fetchJobs]);

  // Handle Apply Submission directly or from modal
  const handleApply = async (job: Job) => {
    setSelectedJob(job);
    setModalFeedback(null);
  };

  const confirmApplication = async (jobToApply?: Job) => {
    const targetJob = jobToApply || selectedJob;
    if (!targetJob) return;

    setIsApplying(true);
    setModalFeedback(null);

    // Resolve authoritative student ID:
    // If studentId is set, use it; otherwise fallback to currentStudent.id or 1
    const studentId = currentStudent.studentId || (currentStudent.role === 'STUDENT' ? currentStudent.id : 1);
    const userId = currentStudent.id;
    const res = await applicationService.applyJob(studentId, targetJob.id, userId);

    setIsApplying(false);

    if (res.success) {
      setModalFeedback({
        type: 'success',
        message: res.message || 'Application submitted successfully! Status: APPLIED.'
      });
      showToast(`✓ Applied for "${targetJob.title}" successfully! Status: APPLIED.`, 'success');
      // Refresh vacancies and jobs in background
      fetchJobs();
    } else {
      setModalFeedback({
        type: res.reason === 'ALREADY_APPLIED' ? 'warning' : 'danger',
        message: res.message || 'Failed to submit application.'
      });
      showToast(res.message || 'Application rejected.', res.reason === 'ALREADY_APPLIED' ? 'warning' : 'danger');
    }
  };

  const handleResetFilters = () => {
    setSearchTerm('');
    setSelectedBranch('ALL');
    setActiveCategory(null);
    setSortBy('default');
    setEligibleOnly(false);
  };

  return (
    <div className="container py-4">
      {/* Toast Notification */}
      {toastMessage && (
        <div
          className={`alert alert-${toastMessage.type === 'danger' ? 'danger' : toastMessage.type === 'warning' ? 'warning' : 'success'} border-2 border-dark rounded-3 position-fixed top-0 start-50 translate-middle-x mt-4 shadow-lg`}
          style={{ zIndex: 1060, maxWidth: '90%' }}
        >
          <div className="d-flex align-items-center gap-2">
            <span>{toastMessage.type === 'success' ? '✓' : '⚠️'}</span>
            <span className="fw-semibold small">{toastMessage.text}</span>
          </div>
        </div>
      )}

      {/* HERO SECTION */}
      <div className="row align-items-center mb-5 pt-3">
        <div className="col-lg-7" style={{ minWidth: 0 }}>
          <div className="d-flex align-items-center gap-2 mb-3 flex-wrap">
            <span className="badge-pill-yellow">🚀 Placement Season Active</span>
            <span className="badge-pill-green">Spring Boot + MySQL Connected</span>
            {eligibleOnly && (
              <span className="badge-pill-lilac">🎯 Eligible Openings Only</span>
            )}
          </div>
          <h1
            className="fw-bolder mb-3"
            style={{
              color: '#0F4A37',
              letterSpacing: '-1px',
              lineHeight: 1.15,
              fontSize: 'clamp(2.1rem, 4.8vw, 3.25rem)'
            }}
          >
            Discover a job <br />that suits you!
          </h1>
          <p className="lead text-muted mb-4 fs-6" style={{ maxWidth: '520px' }}>
            Thousands of opportunities from verified corporate technology partners are available.
            Filter by branch eligibility, deadlines, and salary packages.
          </p>

          {/* Search Bar matching Reference UI */}
          <div
            className="p-2 bg-white rounded-4 rounded-sm-pill border border-2 border-dark d-flex flex-column flex-sm-row align-items-stretch align-items-sm-center gap-2 mb-4"
            style={{ boxShadow: '4px 4px 0px #1E293B', maxWidth: '580px', minWidth: 0 }}
          >
            <div className="px-3 border-end-sm border-2 border-secondary-subtle">
              <select
                className="form-select border-0 bg-transparent fw-bold small p-0"
                style={{ minWidth: '110px', boxShadow: 'none' }}
                value={selectedBranch}
                onChange={(e) => setSelectedBranch(e.target.value)}
                disabled={eligibleOnly}
              >
                <option value="ALL">All Branches</option>
                <option value="CSE">CSE</option>
                <option value="IT">IT</option>
                <option value="ECE">ECE</option>
                <option value="EEE">EEE</option>
                <option value="MECH">MECH</option>
              </select>
            </div>
            <input
              type="text"
              className="form-control border-0 bg-transparent small px-2"
              placeholder="Search by job title, company, or city..."
              style={{ boxShadow: 'none', minWidth: 0 }}
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
            <button
              className="btn rounded-circle d-none d-sm-flex align-items-center justify-content-center p-2 border border-2 border-dark"
              style={{ backgroundColor: '#DDD6FE', width: '42px', height: '42px', flexShrink: 0 }}
              onClick={fetchJobs}
              title="Search Opportunities"
            >
              🔍
            </button>
            <button
              className="btn btn-dark d-sm-none w-100 rounded-pill py-2 fw-bold small"
              onClick={fetchJobs}
            >
              🔍 Search Openings
            </button>
          </div>

          {/* Controls: Sort and Eligible Only Toggle */}
          <div className="d-flex flex-wrap align-items-center gap-3 pt-1">
            {/* Eligible Only Toggle */}
            <div
              className={`px-3 py-2 rounded-pill border border-2 border-dark d-flex align-items-center gap-2 ${eligibleOnly ? 'bg-success text-white' : 'bg-white text-dark'}`}
              style={{ cursor: 'pointer', boxShadow: '2px 2px 0px #1E293B', userSelect: 'none' }}
              onClick={() => setEligibleOnly(!eligibleOnly)}
            >
              <input
                type="checkbox"
                className="form-check-input mt-0"
                checked={eligibleOnly}
                onChange={() => {}} // Handled by container onClick
                style={{ cursor: 'pointer' }}
              />
              <span className="small fw-bold">Eligible Only (CGPA &ge; {currentStudent.cgpa || 8.0})</span>
            </div>

            {/* Sort Dropdown */}
            <div className="d-flex align-items-center gap-2 bg-white px-3 py-1 rounded-pill border border-2 border-dark" style={{ boxShadow: '2px 2px 0px #1E293B' }}>
              <span className="small fw-bold text-muted">Sort:</span>
              <select
                className="form-select form-select-sm border-0 bg-transparent fw-bold p-0"
                style={{ boxShadow: 'none', cursor: 'pointer', width: 'auto' }}
                value={sortBy}
                onChange={(e) => setSortBy(e.target.value as any)}
              >
                <option value="default">Default Order</option>
                <option value="deadline">Application Deadline 📅</option>
                <option value="package">Highest Package 💰</option>
              </select>
            </div>
          </div>
        </div>

        {/* Hero Graphic / Badge Card */}
        <div className="col-lg-5 text-center d-none d-lg-block">
          <div
            className="p-5 rounded-4 border border-2 border-dark position-relative"
            style={{ backgroundColor: '#e8f5ec', boxShadow: '6px 6px 0px #1E293B' }}
          >
            <div className="fs-1 mb-2">👨‍💻 👩‍💼 🧑‍🔬</div>
            <h4 className="fw-bolder" style={{ color: '#0F4A37' }}>
              Campus Placement Portal
            </h4>
            <p className="text-muted small mb-3">
              Direct campus recruitment drives, verified roles, atomic application tracking, and automated eligibility checking.
            </p>
            <div className="d-flex justify-content-center gap-2 flex-wrap">
              <span className="badge-pill-yellow">Highest: ₹22.0 LPA</span>
              <span className="badge-pill-lilac">Avg: ₹13.0 LPA</span>
              <span className="badge-pill-green">Verified Companies</span>
            </div>
          </div>
        </div>
      </div>

      {/* QUICK CATEGORY PILLS */}
      <div className="row g-3 mb-5">
        <div className="col-md-4">
          <div
            className={`p-3 border border-2 border-dark rounded-4 d-flex justify-content-between align-items-center ${activeCategory === 'Remote' ? 'border-success border-3 shadow' : ''}`}
            style={{ backgroundColor: '#DDD6FE', boxShadow: '3px 3px 0px #1E293B', cursor: 'pointer' }}
            onClick={() => setActiveCategory(activeCategory === 'Remote' ? null : 'Remote')}
          >
            <div className="d-flex align-items-center gap-3">
              <span className="fs-3">💻</span>
              <div>
                <h6 className="fw-bold mb-0 text-dark">Remote Jobs</h6>
                <small className="text-muted">Work from anywhere</small>
              </div>
            </div>
            <span className="fs-4 fw-bold">↙</span>
          </div>
        </div>

        <div className="col-md-4">
          <div
            className={`p-3 border border-2 border-dark rounded-4 d-flex justify-content-between align-items-center ${activeCategory === 'HighPackage' ? 'border-success border-3 shadow' : ''}`}
            style={{ backgroundColor: '#FEE054', boxShadow: '3px 3px 0px #1E293B', cursor: 'pointer' }}
            onClick={() => setActiveCategory(activeCategory === 'HighPackage' ? null : 'HighPackage')}
          >
            <div className="d-flex align-items-center gap-3">
              <span className="fs-3">⚡</span>
              <div>
                <h6 className="fw-bold mb-0 text-dark">Dream Packages</h6>
                <small className="text-muted">₹14+ LPA vacancies</small>
              </div>
            </div>
            <span className="fs-4 fw-bold">↙</span>
          </div>
        </div>

        <div className="col-md-4">
          <div
            className={`p-3 border border-2 border-dark rounded-4 d-flex justify-content-between align-items-center ${activeCategory === 'Internship' ? 'border-success border-3 shadow' : ''}`}
            style={{ backgroundColor: '#DDD6FE', boxShadow: '3px 3px 0px #1E293B', cursor: 'pointer' }}
            onClick={() => setActiveCategory(activeCategory === 'Internship' ? null : 'Internship')}
          >
            <div className="d-flex align-items-center gap-3">
              <span className="fs-3">⏱️</span>
              <div>
                <h6 className="fw-bold mb-0 text-dark">Internships</h6>
                <small className="text-muted">Pre-placement training</small>
              </div>
            </div>
            <span className="fs-4 fw-bold">↙</span>
          </div>
        </div>
      </div>

      {/* JOBS GRID HEADER */}
      <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
        <div>
          <h3 className="fw-bolder mb-0" style={{ color: '#0F4A37' }}>
            Available Openings ({jobs.length})
          </h3>
          <p className="text-muted small mb-0">
            {isLoading ? 'Fetching vacancies from backend...' : eligibleOnly ? 'Showing jobs satisfying your CGPA, branch, deadline, and vacancy criteria' : 'Showing latest verified campus job postings'}
          </p>
        </div>
        <div className="d-flex gap-2 flex-wrap">
          {(activeCategory || eligibleOnly || sortBy !== 'default') && (
            <button
              className="btn btn-sm btn-outline-dark rounded-pill fw-bold"
              onClick={handleResetFilters}
            >
              Reset Filters ✕
            </button>
          )}
          <button
            className="btn btn-sm btn-outline-dark rounded-pill fw-bold"
            onClick={fetchJobs}
            disabled={isLoading}
          >
            {isLoading ? 'Refreshing...' : '🔄 Refresh Openings'}
          </button>
        </div>
      </div>

      {/* ERROR BANNER */}
      {fetchError && (
        <div className="alert alert-warning border-2 border-dark rounded-3 mb-4 d-flex justify-content-between align-items-center">
          <div>
            <strong>Backend Connection Note:</strong> {fetchError}
          </div>
          <button className="btn btn-sm btn-dark rounded-pill fw-bold" onClick={fetchJobs}>
            Retry
          </button>
        </div>
      )}

      {/* RENDER JOB CARDS */}
      {isLoading ? (
        <div className="text-center py-5">
          <div className="spinner-border text-success mb-2" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
          <div className="text-muted small">Loading opportunities from database...</div>
        </div>
      ) : (
        <div className="row">
          {jobs.length > 0 ? (
            jobs.map((job) => (
              <JobCard key={job.id} job={job} onApplyClick={handleApply} />
            ))
          ) : (
            <div className="col-12 py-5 text-center">
              <div className="p-5 nexus-card bg-white">
                <span className="fs-1">🔍</span>
                <h5 className="fw-bold mt-3">No matching vacancies found</h5>
                <p className="text-muted small">
                  {eligibleOnly
                    ? 'No current vacancies match your profile criteria (CGPA, branch, or deadline).'
                    : 'Try clearing search filters or selecting "All Branches".'}
                </p>
                <button
                  className="nexus-btn-primary py-2 px-4 small"
                  onClick={handleResetFilters}
                >
                  Reset All Filters
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* JOB DETAILS & APPLICATION MODAL */}
      <JobApplicationModal
        job={selectedJob}
        student={currentStudent}
        isOpen={Boolean(selectedJob)}
        onClose={() => {
          setSelectedJob(null);
          setModalFeedback(null);
        }}
        onApply={(job) => confirmApplication(job)}
        isApplying={isApplying}
        feedback={modalFeedback}
      />
    </div>
  );
};
