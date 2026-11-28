import React, { useState, useEffect, useCallback } from 'react';
import { jobService } from '../services/jobService';
import { NaukriJob, JobFilterOptions } from '../types/NaukriJob';
import { NaukriJobCard } from '../components/NaukriJobCard';
import { NaukriJobDetailModal } from '../components/NaukriJobDetailModal';

export const ExploreJobsPage: React.FC = () => {
  // State for jobs and pagination
  const [jobs, setJobs] = useState<NaukriJob[]>([]);
  const [totalJobs, setTotalJobs] = useState<number>(0);
  const [totalPages, setTotalPages] = useState<number>(1);
  const [currentPage, setCurrentPage] = useState<number>(1);
  const [pageSize] = useState<number>(12);

  // Loading and error states
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  // Search & filter inputs
  const [searchInput, setSearchInput] = useState<string>('');
  const [activeSearch, setActiveSearch] = useState<string>('');
  const [selectedLocation, setSelectedLocation] = useState<string>('');
  const [selectedExperience, setSelectedExperience] = useState<string>('');
  const [selectedRoleCategory, setSelectedRoleCategory] = useState<string>('');

  // Filter options loaded from database
  const [filterOptions, setFilterOptions] = useState<JobFilterOptions>({
    locations: [],
    roleCategories: [],
    experiences: []
  });

  // Modal State
  const [selectedJob, setSelectedJob] = useState<NaukriJob | null>(null);

  // 1. Fetch filter options once on mount
  useEffect(() => {
    const fetchOptions = async () => {
      try {
        const options = await jobService.getJobFilterOptions();
        if (options) {
          setFilterOptions({
            locations: options.locations || [],
            roleCategories: options.roleCategories || [],
            experiences: options.experiences || []
          });
        }
      } catch (err) {
        console.warn('[ExploreJobsPage] Could not load dynamic filter options:', err);
      }
    };
    fetchOptions();
  }, []);

  // 2. Fetch jobs from Spring Boot backend (GET /api/jobs)
  const fetchJobs = useCallback(async () => {
    setIsLoading(true);
    setErrorMessage(null);
    try {
      const response = await jobService.getNaukriJobs({
        search: activeSearch || undefined,
        location: selectedLocation || undefined,
        experience: selectedExperience || undefined,
        roleCategory: selectedRoleCategory || undefined,
        page: currentPage,
        size: pageSize
      });

      if (response && Array.isArray(response.jobs)) {
        setJobs(response.jobs);
        setTotalJobs(response.total || 0);
        setTotalPages(response.totalPages || 1);
      } else {
        setJobs([]);
        setTotalJobs(0);
        setTotalPages(1);
      }
    } catch (err: any) {
      console.error('[ExploreJobsPage] Error fetching jobs:', err);
      setErrorMessage(
        err.message || 'Failed to connect to MySQL database via Spring Boot backend.'
      );
    } finally {
      setIsLoading(false);
    }
  }, [activeSearch, selectedLocation, selectedExperience, selectedRoleCategory, currentPage, pageSize]);

  useEffect(() => {
    fetchJobs();
  }, [fetchJobs]);

  // Handle search submission
  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setCurrentPage(1);
    setActiveSearch(searchInput.trim());
  };

  // Reset all filters
  const handleClearFilters = () => {
    setSearchInput('');
    setActiveSearch('');
    setSelectedLocation('');
    setSelectedExperience('');
    setSelectedRoleCategory('');
    setCurrentPage(1);
  };

  // Open job details modal
  const handleViewDetails = (job: NaukriJob) => {
    setSelectedJob(job);
  };

  const handleCloseModal = () => {
    setSelectedJob(null);
  };

  // Pagination navigation
  const handlePageChange = (newPage: number) => {
    if (newPage >= 1 && newPage <= totalPages && newPage !== currentPage) {
      setCurrentPage(newPage);
      window.scrollTo({ top: 300, behavior: 'smooth' });
    }
  };

  // Calculate visible pagination numbers
  const getPaginationNumbers = () => {
    const delta = 2;
    const range: (number | string)[] = [];
    const left = Math.max(2, currentPage - delta);
    const right = Math.min(totalPages - 1, currentPage + delta);

    range.push(1);
    if (left > 2) range.push('...');
    for (let i = left; i <= right; i++) {
      range.push(i);
    }
    if (right < totalPages - 1) range.push('...');
    if (totalPages > 1) range.push(totalPages);

    return range;
  };

  return (
    <div className="container py-4">
      {/* Header Banner */}
      <div
        className="p-4 p-md-5 mb-4 text-white"
        style={{
          backgroundColor: '#0F4A37',
          borderRadius: '16px',
          border: '3px solid #1E293B',
          boxShadow: '6px 6px 0px #1E293B'
        }}
      >
        <div className="row align-items-center">
          <div className="col-lg-8">
            <span
              className="badge bg-warning text-dark fw-bold mb-3 px-3 py-2 text-uppercase font-monospace"
              style={{ border: '2px solid #1E293B', borderRadius: '8px' }}
            >
              LIVE MARKET DATABASE • 30,000+ REAL VACANCIES
            </span>
            <h1 className="fw-bolder display-5 mb-2">Explore Industry Jobs</h1>
            <p className="lead mb-0 opacity-90">
              Browse, filter, and discover career opportunities across India retrieved directly from the MySQL database via Spring Boot JDBC.
            </p>
          </div>
          <div className="col-lg-4 text-lg-end mt-3 mt-lg-0">
            <div className="d-inline-block bg-white text-dark p-3 rounded-3 border-2 border-dark" style={{ border: '2px solid #1E293B' }}>
              <div className="small text-muted fw-semibold">DATABASE STATUS</div>
              <div className="h4 fw-bold text-success mb-0">● Connected (MySQL)</div>
              <div className="small text-muted">Table: naukri_jobs.jobs</div>
            </div>
          </div>
        </div>
      </div>

      {/* Search and Filters Section */}
      <div
        className="card p-4 mb-4"
        style={{
          border: '2px solid #1E293B',
          borderRadius: '14px',
          boxShadow: '4px 4px 0px #1E293B',
          backgroundColor: '#FFFFFF'
        }}
      >
        {/* Search Bar */}
        <form onSubmit={handleSearchSubmit} className="mb-3">
          <div className="input-group input-group-lg">
            <input
              type="text"
              className="form-control"
              placeholder="Search by job title, skills (e.g. Python, React), or industry..."
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              style={{ border: '2px solid #1E293B', borderRadius: '10px 0 0 10px' }}
            />
            <button
              type="submit"
              className="btn btn-warning px-4 fw-bold text-dark d-flex align-items-center gap-2"
              style={{ border: '2px solid #1E293B', borderRadius: '0 10px 10px 0' }}
            >
              <span>🔍</span> Search Jobs
            </button>
          </div>
        </form>

        {/* Dropdown Filters */}
        <div className="row g-2 align-items-center">
          {/* Location Filter */}
          <div className="col-md-3 col-sm-6">
            <label className="small fw-bold text-dark mb-1">📍 Location</label>
            <select
              className="form-select border-2 border-dark"
              value={selectedLocation}
              onChange={(e) => {
                setSelectedLocation(e.target.value);
                setCurrentPage(1);
              }}
            >
              <option value="">All Locations</option>
              {filterOptions.locations.map((loc, idx) => (
                <option key={idx} value={loc}>
                  {loc.length > 30 ? loc.substring(0, 30) + '...' : loc}
                </option>
              ))}
            </select>
          </div>

          {/* Experience Filter */}
          <div className="col-md-3 col-sm-6">
            <label className="small fw-bold text-dark mb-1">💼 Experience</label>
            <select
              className="form-select border-2 border-dark"
              value={selectedExperience}
              onChange={(e) => {
                setSelectedExperience(e.target.value);
                setCurrentPage(1);
              }}
            >
              <option value="">All Experience Levels</option>
              {filterOptions.experiences.map((exp, idx) => (
                <option key={idx} value={exp}>
                  {exp}
                </option>
              ))}
            </select>
          </div>

          {/* Role Category Filter */}
          <div className="col-md-4 col-sm-8">
            <label className="small fw-bold text-dark mb-1">🎯 Role Category</label>
            <select
              className="form-select border-2 border-dark"
              value={selectedRoleCategory}
              onChange={(e) => {
                setSelectedRoleCategory(e.target.value);
                setCurrentPage(1);
              }}
            >
              <option value="">All Categories</option>
              {filterOptions.roleCategories.map((rc, idx) => (
                <option key={idx} value={rc}>
                  {rc.length > 40 ? rc.substring(0, 40) + '...' : rc}
                </option>
              ))}
            </select>
          </div>

          {/* Clear Filters Button */}
          <div className="col-md-2 col-sm-4 text-md-end mt-md-4 mt-2">
            <button
              type="button"
              className="nexus-btn-outline w-100 justify-content-center py-2"
              onClick={handleClearFilters}
              disabled={!activeSearch && !selectedLocation && !selectedExperience && !selectedRoleCategory}
            >
              Reset Filters
            </button>
          </div>
        </div>

        {/* Active Filter Indicators */}
        {(activeSearch || selectedLocation || selectedExperience || selectedRoleCategory) && (
          <div className="d-flex flex-wrap align-items-center gap-2 mt-3 pt-3 border-top border-light">
            <span className="small text-muted fw-bold">Active Filters:</span>
            {activeSearch && (
              <span className="badge bg-warning text-dark border border-dark px-2 py-1">
                Keyword: "{activeSearch}"
              </span>
            )}
            {selectedLocation && (
              <span className="badge bg-success text-white border border-dark px-2 py-1">
                Location: {selectedLocation}
              </span>
            )}
            {selectedExperience && (
              <span className="badge bg-info text-dark border border-dark px-2 py-1">
                Exp: {selectedExperience}
              </span>
            )}
            {selectedRoleCategory && (
              <span className="badge bg-secondary text-white border border-dark px-2 py-1">
                Category: {selectedRoleCategory}
              </span>
            )}
          </div>
        )}
      </div>

      {/* Results Header / Counter */}
      <div className="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
        <div>
          <span className="fw-bold text-dark">
            {isLoading ? 'Searching...' : `Found ${totalJobs.toLocaleString()} matching opportunities`}
          </span>
          {totalJobs > 0 && (
            <span className="small text-muted ms-2">
              (Page {currentPage} of {totalPages.toLocaleString()})
            </span>
          )}
        </div>
        <div className="small text-muted">
          Showing up to {pageSize} items per page
        </div>
      </div>

      {/* Error State */}
      {errorMessage && (
        <div
          className="alert alert-danger p-4 mb-4 border-2 border-dark"
          style={{ borderRadius: '12px', boxShadow: '3px 3px 0px #1E293B' }}
        >
          <div className="d-flex align-items-center justify-content-between flex-wrap gap-2">
            <div>
              <h5 className="fw-bold text-danger mb-1">⚠️ Connection Error</h5>
              <p className="mb-0">{errorMessage}</p>
            </div>
            <button
              className="nexus-btn-primary py-2 px-3 small"
              onClick={() => fetchJobs()}
            >
              Retry Connection ⟳
            </button>
          </div>
        </div>
      )}

      {/* Loading Skeleton State */}
      {isLoading ? (
        <div className="row g-4 mb-4">
          {[...Array(6)].map((_, i) => (
            <div key={i} className="col-12 col-md-6 col-lg-4">
              <div
                className="nexus-card p-4 h-100"
                style={{
                  minHeight: '260px',
                  backgroundColor: '#FFFFFF',
                  animation: 'pulse 1.5s infinite ease-in-out'
                }}
              >
                <div className="d-flex justify-content-between mb-3">
                  <div className="bg-light rounded" style={{ width: '80px', height: '22px' }}></div>
                  <div className="bg-light rounded" style={{ width: '100px', height: '22px' }}></div>
                </div>
                <div className="bg-light rounded mb-2" style={{ width: '90%', height: '26px' }}></div>
                <div className="bg-light rounded mb-4" style={{ width: '60%', height: '18px' }}></div>
                <div className="d-flex gap-2 mb-3">
                  <div className="bg-light rounded-pill" style={{ width: '70px', height: '24px' }}></div>
                  <div className="bg-light rounded-pill" style={{ width: '90px', height: '24px' }}></div>
                </div>
                <div className="mt-auto pt-3 border-top d-flex justify-content-between">
                  <div className="bg-light rounded" style={{ width: '80px', height: '18px' }}></div>
                  <div className="bg-light rounded-pill" style={{ width: '100px', height: '32px' }}></div>
                </div>
              </div>
            </div>
          ))}
        </div>
      ) : jobs.length === 0 && !errorMessage ? (
        /* Empty State */
        <div
          className="card p-5 text-center my-4 border-2 border-dark"
          style={{
            borderRadius: '16px',
            boxShadow: '4px 4px 0px #1E293B',
            backgroundColor: '#FFFFFF'
          }}
        >
          <div style={{ fontSize: '3rem' }}>🔍</div>
          <h4 className="fw-bold mt-2">No Matching Jobs Found</h4>
          <p className="text-muted mb-4" style={{ maxWidth: '500px', margin: '0 auto' }}>
            We couldn't find any job postings matching your current search criteria. Try removing some filters or searching for different keywords.
          </p>
          <div>
            <button
              className="nexus-btn-primary py-2 px-4"
              onClick={handleClearFilters}
            >
              Reset All Filters
            </button>
          </div>
        </div>
      ) : (
        /* Job Cards Grid */
        <div className="row g-4 mb-4">
          {jobs.map((job) => (
            <NaukriJobCard
              key={job.uniqId}
              job={job}
              onViewDetails={handleViewDetails}
            />
          ))}
        </div>
      )}

      {/* Pagination Controls */}
      {totalPages > 1 && !isLoading && (
        <div
          className="d-flex justify-content-center align-items-center gap-2 mt-4 pt-3 flex-wrap"
        >
          <button
            className="nexus-btn-outline px-3 py-2 small"
            onClick={() => handlePageChange(currentPage - 1)}
            disabled={currentPage === 1}
          >
            ← Previous
          </button>

          <div className="d-flex gap-1 flex-wrap">
            {getPaginationNumbers().map((num, idx) =>
              num === '...' ? (
                <span key={idx} className="px-2 py-2 text-muted fw-bold">
                  ...
                </span>
              ) : (
                <button
                  key={idx}
                  className={`btn ${
                    currentPage === num
                      ? 'btn-dark fw-bold border-2 border-dark'
                      : 'btn-outline-dark'
                  }`}
                  style={{
                    borderRadius: '8px',
                    minWidth: '40px',
                    border: '2px solid #1E293B',
                    boxShadow: currentPage === num ? '2px 2px 0px #1E293B' : 'none'
                  }}
                  onClick={() => handlePageChange(Number(num))}
                >
                  {num}
                </button>
              )
            )}
          </div>

          <button
            className="nexus-btn-outline px-3 py-2 small"
            onClick={() => handlePageChange(currentPage + 1)}
            disabled={currentPage === totalPages}
          >
            Next →
          </button>
        </div>
      )}

      {/* Job Details Modal */}
      <NaukriJobDetailModal
        job={selectedJob}
        onClose={handleCloseModal}
      />
    </div>
  );
};
