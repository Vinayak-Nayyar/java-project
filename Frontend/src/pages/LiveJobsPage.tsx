import React, { useCallback, useEffect, useState } from 'react';
import { api } from '../services/api';

interface ExternalJob {
  id: number;
  source: string;
  title: string;
  company?: string;
  location?: string;
  jobType?: string;
  category?: string;
  tags?: string;
  salaryText?: string;
  description?: string;
  applyUrl: string;
  publishedAt?: string;
}

interface Page {
  jobs: ExternalJob[];
  total: number;
  page: number;
  totalPages: number;
}

const SOURCE_NAMES: Record<string, string> = { remotive: 'Remotive', adzuna: 'Adzuna' };

export const LiveJobsPage: React.FC = () => {
  const [search, setSearch] = useState('');
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(1);
  const [data, setData] = useState<Page | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [open, setOpen] = useState<number | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    api
      .get<Page>('/external-jobs', { params: { search: query, page, size: 12 } })
      .then(setData)
      .catch((e) => setError(e?.message || 'Could not load live jobs.'))
      .finally(() => setLoading(false));
  }, [query, page]);

  useEffect(load, [load]);

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(1);
    setQuery(search.trim());
  };

  return (
    <div className="container py-4">
      <div className="mb-3 pb-2 border-bottom border-2 border-dark">
        <span className="badge-pill-yellow mb-2 d-inline-block">Live vacancies</span>
        <h2 className="fw-bolder mb-1" style={{ color: '#0F4A37' }}>Live Job Openings</h2>
        <p className="text-muted small mb-0">
          Fresh listings pulled automatically from free public job boards every few hours. These are external
          jobs: you apply on the original site, and NEXUS does not track the application.
        </p>
      </div>

      <form onSubmit={submit} className="d-flex gap-2 mb-3">
        <input
          className="form-control nexus-input"
          placeholder="Search title, company or skill, e.g. Java, React, data"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <button className="nexus-btn-primary" type="submit">Search</button>
      </form>

      {error && <div className="alert alert-danger border-2 border-dark rounded-3 small">{error}</div>}
      {loading && <div className="text-muted small">Loading...</div>}
      {!loading && data && data.jobs.length === 0 && (
        <div className="nexus-card p-4 text-muted small">
          No live jobs found. If this is a fresh install, the first sync runs about a minute after the backend
          starts. An admin can also trigger it from the API (see the README).
        </div>
      )}

      <div className="row g-3">
        {data?.jobs.map((j) => (
          <div className="col-md-6" key={j.id}>
            <div className="nexus-card p-3 h-100 d-flex flex-column">
              <div className="d-flex justify-content-between gap-2">
                <div style={{ minWidth: 0 }}>
                  <h6 className="fw-bolder mb-0">{j.title}</h6>
                  <div className="text-success fw-bold small">{j.company || 'Company not listed'}</div>
                </div>
                <span className="badge-pill-lilac align-self-start text-nowrap">{SOURCE_NAMES[j.source] || j.source}</span>
              </div>
              <div className="small text-muted mt-1">
                📍 {j.location || 'Location not listed'}
                {j.jobType ? ` · ${j.jobType.replace('_', ' ')}` : ''}
                {j.salaryText ? ` · ${j.salaryText}` : ''}
                {j.publishedAt ? ` · posted ${new Date(j.publishedAt).toLocaleDateString()}` : ''}
              </div>
              {j.tags && <div className="small mt-2">{j.tags}</div>}
              {open === j.id && j.description && (
                <p className="small mt-2" style={{ whiteSpace: 'pre-line', maxHeight: 240, overflowY: 'auto' }}>
                  {j.description}
                </p>
              )}
              <div className="mt-auto pt-3 d-flex gap-2">
                <button className="nexus-btn-outline" onClick={() => setOpen(open === j.id ? null : j.id)}>
                  {open === j.id ? 'Hide details' : 'Details'}
                </button>
                <a className="nexus-btn-primary text-decoration-none" href={j.applyUrl} target="_blank" rel="noopener noreferrer">
                  Apply on {SOURCE_NAMES[j.source] || 'source'} ↗
                </a>
              </div>
            </div>
          </div>
        ))}
      </div>

      {data && data.totalPages > 1 && (
        <div className="d-flex justify-content-center align-items-center gap-3 mt-4">
          <button className="nexus-btn-outline" disabled={page <= 1} onClick={() => setPage(page - 1)}>← Prev</button>
          <span className="small">Page {data.page} of {data.totalPages} ({data.total} jobs)</span>
          <button className="nexus-btn-outline" disabled={page >= data.totalPages} onClick={() => setPage(page + 1)}>Next →</button>
        </div>
      )}

      <p className="small text-muted mt-4 mb-0">
        Remote listings courtesy of <a href="https://remotive.com" target="_blank" rel="noopener noreferrer">Remotive</a>.
        Job data belongs to the original posters.
      </p>
    </div>
  );
};
