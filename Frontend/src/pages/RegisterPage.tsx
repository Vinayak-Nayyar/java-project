import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export const RegisterPage: React.FC = () => {
  const navigate = useNavigate();
  const { register, isAuthenticated, user } = useAuth();
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [rollNumber, setRollNumber] = useState('');
  const [branch, setBranch] = useState('');
  const [cgpa, setCgpa] = useState('');
  const [graduationYear, setGraduationYear] = useState('');
  const [phone, setPhone] = useState('');
  const [inviteCode, setInviteCode] = useState('');
  const [role, setRole] = useState<'STUDENT' | 'ADMIN'>('STUDENT');

  const [errors, setErrors] = useState<Record<string, string>>({});
  const [feedback, setFeedback] = useState<string | null>(null);

  React.useEffect(() => {
    if (isAuthenticated && user) {
      if (user.role === 'ADMIN') {
        navigate('/admin/dashboard', { replace: true });
      } else {
        navigate('/student/dashboard', { replace: true });
      }
    }
  }, [isAuthenticated, user, navigate]);

  const validateEmail = (val: string) => {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const newErrors: Record<string, string> = {};

    if (!fullName.trim()) {
      newErrors.fullName = 'Full Name is required.';
    }

    if (!email.trim()) {
      newErrors.email = 'Email address is required.';
    } else if (!validateEmail(email)) {
      newErrors.email = 'Please provide a valid email format.';
    }

    if (!password) {
      newErrors.password = 'Password is required.';
    } else if (password.length < 6) {
      newErrors.password = 'Password must be at least 6 characters long.';
    }

    if (!confirmPassword) {
      newErrors.confirmPassword = 'Confirm your password.';
    } else if (password !== confirmPassword) {
      newErrors.confirmPassword = 'Passwords do not match.';
    }

    if (role === 'STUDENT') {
      if (!rollNumber.trim()) newErrors.rollNumber = 'Roll number is required.';
      if (!branch.trim()) newErrors.branch = 'Branch is required.';
      const c = parseFloat(cgpa);
      if (isNaN(c) || c < 0 || c > 10) newErrors.cgpa = 'Enter your CGPA (0 to 10).';
      const g = parseInt(graduationYear, 10);
      if (isNaN(g) || g < 2000 || g > 2100) newErrors.graduationYear = 'Enter a valid graduation year.';
    } else if (!inviteCode.trim()) {
      newErrors.inviteCode = 'The admin invite code is required.';
    }

    setErrors(newErrors);

    if (Object.keys(newErrors).length === 0) {
      const res = await register(
        role === 'STUDENT'
          ? {
              name: fullName,
              email,
              password,
              role,
              rollNumber: rollNumber.trim(),
              branch: branch.trim(),
              cgpa: parseFloat(cgpa),
              graduationYear: parseInt(graduationYear, 10),
              phone: phone.trim() || undefined
            }
          : { name: fullName, email, password, role, inviteCode: inviteCode.trim() }
      );
      if (res && res.success === false) {
        setErrors({ form: res.message || 'Registration failed.' });
      } else {
        setFeedback('Registration successful! Welcome to NEXUS Placement Portal.');
        setTimeout(() => {
          if (role === 'ADMIN') {
            navigate('/admin/dashboard');
          } else {
            navigate('/student/dashboard');
          }
        }, 700);
      }
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-8 col-lg-6">
          <div className="nexus-card p-4 p-md-5">
            {/* Header */}
            <div className="text-center mb-4">
              <div
                className="d-inline-flex p-3 rounded-circle mb-3 border border-2 border-dark"
                style={{ backgroundColor: '#DDD6FE', boxShadow: '2px 2px 0px #1E293B' }}
              >
                <span className="fs-3">🎓</span>
              </div>
              <h2 className="fw-bolder" style={{ color: '#0F4A37' }}>Create Your Account</h2>
              <p className="text-muted small">
                Join NEXUS to discover campus placements and corporate opportunities
              </p>
            </div>

            {feedback && (
              <div className="alert alert-success border-2 border-dark rounded-3 small text-center mb-4">
                ✓ {feedback}
              </div>
            )}

            <form onSubmit={handleSubmit} noValidate>
              {/* Role Selection */}
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Select Account Role</label>
                <div className="d-flex gap-2">
                  <button
                    type="button"
                    className={`flex-fill py-2 rounded-pill fw-bold border border-2 border-dark ${
                      role === 'STUDENT' ? 'bg-warning text-dark shadow-sm' : 'bg-light text-muted'
                    }`}
                    onClick={() => setRole('STUDENT')}
                  >
                    Student
                  </button>
                  <button
                    type="button"
                    className={`flex-fill py-2 rounded-pill fw-bold border border-2 border-dark ${
                      role === 'ADMIN' ? 'bg-warning text-dark shadow-sm' : 'bg-light text-muted'
                    }`}
                    onClick={() => setRole('ADMIN')}
                  >
                    Placement Admin
                  </button>
                </div>
              </div>

              {/* Full Name */}
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Full Name</label>
                <input
                  type="text"
                  className={`form-control nexus-input ${errors.fullName ? 'is-invalid border-danger' : ''}`}
                  placeholder="e.g. Aarav Sharma"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                />
                {errors.fullName && <div className="text-danger small mt-1">{errors.fullName}</div>}
              </div>

              {/* Email */}
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Email Address</label>
                <input
                  type="email"
                  className={`form-control nexus-input ${errors.email ? 'is-invalid border-danger' : ''}`}
                  placeholder="e.g. name_be24@thapar.edu (students use their institutional email)"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                />
                {errors.email && <div className="text-danger small mt-1">{errors.email}</div>}
              </div>

              {/* Password */}
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Password</label>
                <input
                  type="password"
                  className={`form-control nexus-input ${errors.password ? 'is-invalid border-danger' : ''}`}
                  placeholder="At least 6 characters"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                />
                {errors.password && <div className="text-danger small mt-1">{errors.password}</div>}
              </div>

              {/* Confirm Password */}
              <div className="mb-4">
                <label className="form-label fw-bold small text-dark">Confirm Password</label>
                <input
                  type="password"
                  className={`form-control nexus-input ${errors.confirmPassword ? 'is-invalid border-danger' : ''}`}
                  placeholder="Re-enter password"
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                />
                {errors.confirmPassword && (
                  <div className="text-danger small mt-1">{errors.confirmPassword}</div>
                )}
              </div>

              {role === 'STUDENT' && (
              <>
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Roll Number</label>
                <input
                  type="text"
                  className={`form-control nexus-input ${errors.rollNumber ? 'is-invalid border-danger' : ''}`}
                  placeholder="e.g. 1024030924"
                  value={rollNumber}
                  onChange={(e) => setRollNumber(e.target.value)}
                />
                {errors.rollNumber && <div className="text-danger small mt-1">{errors.rollNumber}</div>}
              </div>
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Branch</label>
                <input
                  type="text"
                  className={`form-control nexus-input ${errors.branch ? 'is-invalid border-danger' : ''}`}
                  placeholder="e.g. Computer Science & Engineering"
                  value={branch}
                  onChange={(e) => setBranch(e.target.value)}
                />
                {errors.branch && <div className="text-danger small mt-1">{errors.branch}</div>}
              </div>
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">CGPA (0 to 10)</label>
                <input
                  type="text"
                  className={`form-control nexus-input ${errors.cgpa ? 'is-invalid border-danger' : ''}`}
                  placeholder="e.g. 8.5"
                  value={cgpa}
                  onChange={(e) => setCgpa(e.target.value)}
                />
                {errors.cgpa && <div className="text-danger small mt-1">{errors.cgpa}</div>}
              </div>
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Graduation Year</label>
                <input
                  type="text"
                  className={`form-control nexus-input ${errors.graduationYear ? 'is-invalid border-danger' : ''}`}
                  placeholder="e.g. 2027"
                  value={graduationYear}
                  onChange={(e) => setGraduationYear(e.target.value)}
                />
                {errors.graduationYear && <div className="text-danger small mt-1">{errors.graduationYear}</div>}
              </div>
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Phone (optional)</label>
                <input
                  type="text"
                  className={`form-control nexus-input ${errors.phone ? 'is-invalid border-danger' : ''}`}
                  placeholder="e.g. +91 98765 43210"
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                />
                {errors.phone && <div className="text-danger small mt-1">{errors.phone}</div>}
              </div>
              </>
              )}
              {role === 'ADMIN' && (
              <div className="mb-3">
                <label className="form-label fw-bold small text-dark">Admin Invite Code</label>
                <input
                  type="password"
                  className={`form-control nexus-input ${errors.inviteCode ? 'is-invalid border-danger' : ''}`}
                  placeholder="Provided by the placement cell"
                  value={inviteCode}
                  onChange={(e) => setInviteCode(e.target.value)}
                />
                {errors.inviteCode && <div className="text-danger small mt-1">{errors.inviteCode}</div>}
              </div>
              )}
              {errors.form && (
                <div className="alert alert-danger border-2 border-dark rounded-3 small mb-3">{errors.form}</div>
              )}

              {/* Submit Button */}
              <button type="submit" className="nexus-btn-primary w-100 justify-content-center py-2 mb-3">
                Complete Registration ↗
              </button>

              <div className="text-center small text-muted">
                Already registered?{' '}
                <Link to="/login" className="fw-bold text-success text-decoration-none">
                  Sign In
                </Link>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
};
