export interface NaukriJob {
  uniqId: string;
  crawlTimestamp: string;
  jobTitle: string;
  jobSalary: string;
  jobExperienceRequired: string;
  keySkills: string;
  roleCategory: string;
  location: string;
  functionalArea: string;
  industry: string;
  role: string;
}

export interface NaukriJobPageResponse {
  jobs: NaukriJob[];
  total: number;
  page: number;
  size: number;
  totalPages: number;
}

export interface JobFilterOptions {
  locations: string[];
  roleCategories: string[];
  experiences: string[];
}
