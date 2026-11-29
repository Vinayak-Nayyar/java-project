# NEXUS: local setup, verification and demo guide

## 1. One-time setup

1. Install JDK 17, Maven 3.9+, Node 18+, MySQL 8.
2. Databases: `placement_management` (app data) and `naukri_jobs` (your imported dataset, table `jobs`). Both must already exist.
3. Set environment variables (PowerShell, current window):

```powershell
$env:DB_HOST="localhost"
$env:DB_USER="root"
$env:DB_PASSWORD="your-mysql-password"
$env:NEXUS_AUTH_SECRET="any-long-random-string-at-least-16-chars"
$env:NEXUS_ADMIN_INVITE_CODE="pick-a-private-code"
```

Never put these in a file that is committed. `.env.example` lists every variable.

Optional:
- `NEXUS_ALLOWED_EMAIL_DOMAIN` (default `thapar.edu`): students must register with this email domain. Set it to an empty string to allow any email.
- `ADZUNA_APP_ID` + `ADZUNA_APP_KEY`: free keys from https://developer.adzuna.com (no card) add Indian job listings to Live Jobs. Without them only Remotive (no key needed) is used.
- `LLM_API_KEY`, `LLM_BASE_URL`, `LLM_MODEL`: AI-written resume feedback. **Off by default.** The ATS score works fully offline. Turn it on only with a key you own.

## 2. Run

```powershell
# terminal 1
cd Backend
mvn spring-boot:run

# terminal 2
cd Frontend
npm install
npm run dev
```
Open http://localhost:5173. On first start the backend creates the new tables (`student_resumes`, `resume_analyses`, `external_jobs`, `external_job_sync_log`). It only uses `CREATE TABLE IF NOT EXISTS`; nothing existing is altered or deleted.

## 3. Check your database (read-only)

```powershell
mysql -u root -p < Database/verify_nexus.sql
```
Look for: Naukri row count (about 30,000), no duplicate IDs, no rows listed under the BCrypt check, and `live_jobs > 0` a few minutes after the backend starts.

## 4. Automated tests

```powershell
cd Backend
mvn test
cd ../Frontend
npm run build
```
`mvn test` covers the login-token security, the route permission rules (student vs admin vs ownership), the ATS scorer, PDF extraction and the live-job parsers. These tests do not need MySQL.

## 5. Security notes

- Rotate your MySQL password: the old one was committed to GitHub, so it is in the history.
- Admin accounts can only be created with `NEXUS_ADMIN_INVITE_CODE`.
- Login returns an 8 hour signed token. Roles and student IDs always come from the token, never from the request.
- The email-change flow returns the 6-digit code in the API response because no mail server is configured. That is fine for a demo, not for production.

## 6. Live jobs

The backend pulls Remotive (remote software jobs) every 6 hours, keeping to Remotive's request limit, and lists them on **Live Jobs**. These are external jobs: the Apply button opens the original site and NEXUS does not record an application. Campus jobs and the Naukri dataset are separate and untouched.
Admins can trigger a sync: `POST /api/external-jobs/sync` with the admin token (it skips a source synced in the last 6 hours).

## 7. Demo cases for your teacher

| # | Show | Expected |
|---|------|----------|
| 1 | Register a student with a non-thapar email | Rejected with a clear message |
| 2 | Register a student, then log in | Logged in, dashboard shows your own details, no fake data |
| 3 | Register an admin without the invite code | Rejected |
| 4 | As a student, call `PUT /api/applications/1/status` or open `/admin/dashboard` | 403 / Access Restricted |
| 5 | Explore Jobs, search "Java Developer" | Real rows from the Naukri table; unknown salary shows "Not Disclosed" |
| 6 | Campus Jobs as a student with CGPA 7 | Jobs with min CGPA above 7 are not offered; forcing an apply returns the CGPA error |
| 7 | Apply twice to the same campus job | Second attempt: "already applied" |
| 8 | Admin: shortlist an applicant | Student's My Applications shows SHORTLISTED |
| 9 | Profile: upload a non-PDF | Rejected. Upload a real PDF: saved, "View Document" opens it |
| 10 | Career Intelligence > Resume Analyzer, pick a job | Score out of 100, missing keywords, fixes |
| 11 | Live Jobs | Fresh Remotive listings, Apply opens the source site |
| 12 | Admin dashboard | Numbers match `Database/verify_nexus.sql` counts |
