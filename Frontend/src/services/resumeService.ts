import { api, API_BASE_URL, authHeaders } from './api';

export interface ResumeInfo {
  fileName: string;
  sizeBytes: number;
  uploadedAt?: string;
}

export interface AtsBreakdownItem {
  category: string;
  points: number;
  max: number;
  detail: string;
}

export interface AtsAnalysis {
  readable: boolean;
  score: number;
  grade: string;
  summary: string;
  target?: string | null;
  matchedKeywords?: string[];
  missingKeywords?: string[];
  detectedSkills?: string[];
  sectionsFound?: string[];
  sectionsMissing?: string[];
  wordCount: number;
  breakdown: AtsBreakdownItem[];
  suggestions: string[];
  engine: string;
  aiFeedback?: string;
}

export interface AnalyzeTarget {
  jobId?: number;
  naukriUniqId?: string;
  targetRole?: string;
  jobDescription?: string;
}

export const resumeService = {
  async getInfo(studentId: number): Promise<ResumeInfo | null> {
    const res = await api.get<{ resume: ResumeInfo | null }>(`/students/${studentId}/resume/info`);
    return res.resume || null;
  },

  async upload(studentId: number, file: File): Promise<ResumeInfo> {
    const form = new FormData();
    form.append('file', file);
    const res = await api.post<{ resume: ResumeInfo }>(`/students/${studentId}/resume`, form);
    return res.resume;
  },

  async remove(studentId: number): Promise<void> {
    await api.delete(`/students/${studentId}/resume`);
  },

  /** Opens the stored PDF in a new tab (the request carries the login token). */
  async open(studentId: number): Promise<void> {
    const resp = await fetch(`${API_BASE_URL}/students/${studentId}/resume`, { headers: authHeaders() });
    if (!resp.ok) throw new Error('Could not load the resume.');
    const blob = await resp.blob();
    window.open(URL.createObjectURL(blob), '_blank');
  },

  async analyze(studentId: number, target: AnalyzeTarget): Promise<AtsAnalysis> {
    const res = await api.post<{ analysis: AtsAnalysis }>(`/students/${studentId}/resume/analyze`, target);
    return res.analysis;
  }
};
