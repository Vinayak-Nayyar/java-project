import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { Navbar } from './components/Navbar';
import { Footer } from './components/Footer';
import { LoginPage } from './pages/LoginPage';
import { RegisterPage } from './pages/RegisterPage';
import { StudentDashboard } from './pages/StudentDashboard';
import { BrowseJobsPage } from './pages/BrowseJobsPage';
import { ExploreJobsPage } from './pages/ExploreJobsPage';
import { AdminDashboard } from './pages/AdminDashboard';
import { ManageCompaniesPage } from './pages/ManageCompaniesPage';
import { MyApplicationsPage } from './pages/MyApplicationsPage';
import { AdminApplicantsPage } from './pages/AdminApplicantsPage';
import { ProfilePage } from './pages/ProfilePage';
import { LiveJobsPage } from './pages/LiveJobsPage';
import { ProtectedRoute } from './components/ProtectedRoute';

export const App: React.FC = () => {
  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />

      <main className="flex-grow-1">
        <Routes>
          {/* Default redirect to Explore Jobs */}
          <Route path="/" element={<Navigate to="/explore-jobs" replace />} />

          {/* Dedicated Explore Jobs Page (30,000+ Naukri MySQL dataset) */}
          <Route path="/explore-jobs" element={<ExploreJobsPage />} />
          <Route path="/explore" element={<ExploreJobsPage />} />

          {/* Live vacancies from free job boards (external, link-out apply) */}
          <Route path="/live-jobs" element={<LiveJobsPage />} />

          {/* Public Authentication Pages */}
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          {/* Campus Placement Opportunities */}
          <Route path="/student/jobs" element={<BrowseJobsPage />} />

          {/* Protected Student Portal & Applications */}
          <Route
            path="/student/dashboard"
            element={
              <ProtectedRoute allowedRoles={['STUDENT']}>
                <StudentDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/student/applications"
            element={
              <ProtectedRoute allowedRoles={['STUDENT']}>
                <MyApplicationsPage />
              </ProtectedRoute>
            }
          />

          {/* Protected Profile Page (All authenticated users) */}
          <Route
            path="/profile"
            element={
              <ProtectedRoute allowedRoles={['STUDENT', 'ADMIN']}>
                <ProfilePage />
              </ProtectedRoute>
            }
          />

          {/* Protected Admin Portal & Management */}
          <Route
            path="/admin/dashboard"
            element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <AdminDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/companies"
            element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <ManageCompaniesPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/applicants"
            element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <AdminApplicantsPage />
              </ProtectedRoute>
            }
          />

          {/* Fallback route */}
          <Route path="*" element={<Navigate to="/explore-jobs" replace />} />
        </Routes>
      </main>

      <Footer />
    </div>
  );
};

export default App;
