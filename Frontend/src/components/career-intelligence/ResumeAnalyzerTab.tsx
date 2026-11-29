import React, { useEffect, useRef, useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { jobService } from '../../services/jobService';
import { resumeService, AtsAnalysis, ResumeInfo, AnalyzeTarget } from '../../services/resumeService';
import { Job } from '../../types/Job';

type TargetMode = 'general' | 'campus' | 'role' | 'description';

export const ResumeAnalyzerTab: React.FC = () => {
  const { user } = useAuth();
  const studentId = user?.role === 'STUDENT' ? user.studentId ?? 0 : 0;

  const [info, setInfo] = useState<ResumeInfo | null>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<AtsAnalysis | null>(null);

  const [mode, setMode] = useState<TargetMode>('general');
  const [jobs, setJobs] = useState<Job[]>([]);
  const [jobId, setJobId] = useState<number>(0);
  const [role, setRole] = useState('');
  const [description, setDescription] = useState('');
  const fileRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    if (!studentId) return;
    resumeService.getInfo(studentId).then(setInfo).catch(() => undefined);
    jobService
      .getJobs()
      .then((list) => {
        setJobs(list);
        if (list.length) setJobId(list[0].id);
      })
      .catch(() => undefined);
  }, [studentId]);

  const upload = async (file: File) => {
    setError(null);
    if (!file.name.toLowerCase().endsWith('.pdf')) return setError('Only PDF files (.pdf) are supported.');
    if (file.size > 5 * 1024 * 1024) return setError('The file is larger than 5 MB.');
    setBusy(true);
    try {
      setInfo(await resumeService.upload(studentId, file));
      setResult(null);
    } catch (e: any) {
      setError(e?.message || 'Upload failed.');
    } finally {
      setBusy(false);
      if (fileRef.current) fileRef.current.value = '';
    }
  };

  const analyze = async () => {
    setError(null);
    const target: AnalyzeTarget = {};
    if (mode === 'campus' && jobId) target.jobId = jobId;
    if (mode === 'role') {
      if (!role.trim()) return setError('Type the role you are targeting, e.g. Java Developer.');
      target.targetRole = role.trim();
    }
    if (mode === 'description') {
      if (description.trim().length < 30) return setError('Paste the full job description (at least a few lines).');
      target.jobDescription = description.trim();
      target.targetRole = role.trim() || undefined;
    }
    setBusy(true);
    try {
      setResult(await resumeService.analyze(studentId, target));
    } catch (e: any) {
      setError(e?.message || 'Analysis failed.');
    } finally {
      setBusy(false);
    }
  };

  const scoreColor = (n: number) => (n >= 75 ? 'text-success' : n >= 55 ? 'text-warning' : 'text-danger');

  if (!studentId) {
    return <div className="py-4 text-muted small">Log in as a student to analyze your resume.</div>;
  }

  return (
    <div className="py-2">
      <div className="mb-4 pb-3 border-bottom border-2 border-light">
        <span className="badge-pill-yellow mb-2 d-inline-block">ATS Resume Scanner</span>
        <h4 className="fw-bolder mb-1" style={{ color: '#0F4A37' }}>Resume Analyzer</h4>
        <p className="text-muted small mb-0">
          Upload your PDF resume and see how an Applicant Tracking System would read it, what keywords are missing and what to fix.
        </p>
      </div>

      {error && <div className="alert alert-danger border-2 border-dark rounded-3 small">{error}</div>}

      <div className="row g-3">
        <div className="col-lg-5">
          <div className="nexus-card p-3 mb-3">
            <h6 className="fw-bold">1. Your resume (PDF, max 5 MB)</h6>
            {info ? (
              <div className="small mb-2">
                <strong>{info.fileName}</strong> <span className="text-muted">({Math.round(info.sizeBytes / 1024)} KB)</span>
              </div>
            ) : (
              <div className="small text-muted mb-2">No resume uploaded yet.</div>
            )}
            <input
              ref={fileRef}
              type="file"
              accept="application/pdf,.pdf"
              className="d-none"
              onChange={(e) => e.target.files?.[0] && upload(e.target.files[0])}
            />
            <button className="nexus-btn-outline" disabled={busy} onClick={() => fileRef.current?.click()}>
              {info ? 'Replace PDF' : 'Upload PDF'}
            </button>
          </div>

          <div className="nexus-card p-3">
            <h6 className="fw-bold">2. What are you applying for?</h6>
            <select className="form-select nexus-input mb-2" value={mode} onChange={(e) => setMode(e.target.value as TargetMode)}>
              <option value="general">General check (no specific job)</option>
              <option value="campus">A campus placement job</option>
              <option value="role">A role I type (e.g. Java Developer)</option>
              <option value="description">A pasted job description</option>
            </select>
            {mode === 'campus' && (
              <select className="form-select nexus-input mb-2" value={jobId} onChange={(e) => setJobId(Number(e.target.value))}>
                {jobs.map((j) => (
                  <option key={j.id} value={j.id}>
                    {j.title} - {j.companyName}
                  </option>
                ))}
              </select>
            )}
            {(mode === 'role' || mode === 'description') && (
              <input
                className="form-control nexus-input mb-2"
                placeholder="Target role, e.g. Backend Developer"
                value={role}
                onChange={(e) => setRole(e.target.value)}
              />
            )}
            {mode === 'description' && (
              <textarea
                className="form-control nexus-input mb-2"
                rows={6}
                placeholder="Paste the job description here"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
              />
            )}
            <button className="nexus-btn-primary" disabled={busy || !info} onClick={analyze}>
              {busy ? 'Working...' : 'Analyze my resume'}
            </button>
          </div>
        </div>

        <div className="col-lg-7">
          {!result && (
            <div className="nexus-card p-4 text-muted small">
              Your score, keyword gaps and fixes will appear here. The analysis runs on the server from your stored PDF.
            </div>
          )}
          {result && !result.readable && (
            <div className="alert alert-warning border-2 border-dark rounded-3 small">{result.summary}</div>
          )}
          {result && result.readable && (
            <div className="nexus-card p-4">
              <div className="d-flex align-items-center gap-3 mb-3">
                <div className={`display-4 fw-bolder ${scoreColor(result.score)}`}>{result.score}</div>
                <div>
                  <div className="fw-bold">{result.grade}</div>
                  <div className="small text-muted">out of 100{result.target ? ` for "${result.target}"` : ''}</div>
                </div>
              </div>

              {result.breakdown.map((b) => (
                <div key={b.category} className="mb-2">
                  <div className="d-flex justify-content-between small fw-bold">
                    <span>{b.category}</span>
                    <span>{b.points}/{b.max}</span>
                  </div>
                  <div className="progress" style={{ height: 8 }}>
                    <div className="progress-bar bg-success" style={{ width: `${(b.points / b.max) * 100}%` }} />
                  </div>
                  <div className="small text-muted">{b.detail}</div>
                </div>
              ))}

              {!!result.missingKeywords?.length && (
                <div className="mt-3">
                  <div className="fw-bold small mb-1">Missing keywords</div>
                  {result.missingKeywords.map((k) => (
                    <span key={k} className="badge-pill-red me-1 mb-1 d-inline-block">{k}</span>
                  ))}
                </div>
              )}
              {!!result.matchedKeywords?.length && (
                <div className="mt-3">
                  <div className="fw-bold small mb-1">Matched keywords</div>
                  {result.matchedKeywords.map((k) => (
                    <span key={k} className="badge-pill-green me-1 mb-1 d-inline-block">{k}</span>
                  ))}
                </div>
              )}

              <div className="mt-3">
                <div className="fw-bold small mb-1">What to improve</div>
                <ul className="small mb-0">
                  {result.suggestions.length === 0 && <li>Nothing major. Keep your resume tailored to each job.</li>}
                  {result.suggestions.map((s, i) => (
                    <li key={i}>{s}</li>
                  ))}
                </ul>
              </div>

              {result.aiFeedback && (
                <div className="mt-3 p-3 rounded-3 border border-2 border-dark small" style={{ backgroundColor: '#F8FAF7' }}>
                  <div className="fw-bold mb-1">AI feedback</div>
                  {result.aiFeedback}
                </div>
              )}
              <div className="small text-muted mt-3">
                Scored with NEXUS's built-in rule-based ATS engine. The score is an estimate, not what any single employer's system will output.
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
