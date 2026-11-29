import React, { createContext, useContext, useState, useEffect } from 'react';
import { AuthUser, UserRole } from '../types/AuthUser';
import { API_BASE_URL, TOKEN_KEY, UNAUTHORIZED_EVENT, authHeaders } from '../services/api';

interface EmailChangeRequestResult {
  success: boolean;
  message: string;
  simulatedOtp?: string;
  newEmail?: string;
  expiresAt?: string;
}

interface AuthContextType {
  user: AuthUser | null;
  isAuthenticated: boolean;
  login: (email: string, password?: string, role?: UserRole) => Promise<{ success: boolean; message?: string }>;
  register: (data: {
    name: string;
    email: string;
    password?: string;
    role: UserRole;
    phone?: string;
    branch?: string;
    cgpa?: number;
    graduationYear?: number;
    rollNumber?: string;
    inviteCode?: string;
  }) => Promise<{ success: boolean; message?: string }>;
  updateProfile: (data: Partial<AuthUser>) => Promise<{ success: boolean; message?: string }>;
  requestEmailChange: (newEmail: string) => Promise<EmailChangeRequestResult>;
  verifyEmailChange: (newEmail: string, otpCode: string) => Promise<{ success: boolean; message: string }>;
  logout: () => void;
}

const STORAGE_KEY = 'nexus_auth_user';

// Empty placeholder used only where a page renders before a student is logged in.
// It carries no personal data; protected pages never show it (they require login).
export const GUEST_STUDENT: AuthUser = {
  id: 0,
  studentId: 0,
  name: '',
  email: '',
  role: 'STUDENT',
  skills: []
};

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<AuthUser | null>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved && localStorage.getItem(TOKEN_KEY)) {
        return JSON.parse(saved);
      }
    } catch (e) {
      console.error('[AuthContext] Failed reading stored auth user:', e);
    }
    return null;
  });

  // Sync to localStorage whenever user changes
  useEffect(() => {
    try {
      if (user) {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(user));
      } else {
        localStorage.removeItem(STORAGE_KEY);
      }
    } catch (e) {
      console.error('[AuthContext] Failed saving user to localStorage:', e);
    }
  }, [user]);

  const toAuthUser = (u: any): AuthUser => ({
    id: u.id,
    studentId: u.studentId,
    name: u.name,
    email: u.email,
    role: u.role as UserRole,
    phone: u.phone,
    location: u.location,
    college: u.college,
    degree: u.degree,
    rollNumber: u.rollNumber,
    branch: u.branch,
    graduationYear: u.graduationYear,
    cgpa: u.cgpa,
    skills: u.skills || [],
    resumeUrl: u.resumeUrl
  });

  const startSession = (data: any) => {
    if (data.token) localStorage.setItem(TOKEN_KEY, data.token);
    setUser(toAuthUser(data.user));
  };

  const login = async (
    email: string,
    password?: string,
    _chosenRole?: UserRole
  ): Promise<{ success: boolean; message?: string }> => {
    if (!password) return { success: false, message: 'Password is required.' };
    try {
      const resp = await fetch(`${API_BASE_URL}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: email.trim().toLowerCase(), password })
      });
      const data = await resp.json();
      if (resp.ok && data.success && data.user && data.token) {
        startSession(data);
        return { success: true, message: data.message || 'Login successful.' };
      }
      return { success: false, message: data.message || 'Invalid email or password.' };
    } catch {
      return {
        success: false,
        message: 'Cannot reach the NEXUS server. Make sure the Spring Boot backend is running on port 8080.'
      };
    }
  };

  const register = async (data: {
    name: string;
    email: string;
    password?: string;
    role: UserRole;
    phone?: string;
    branch?: string;
    cgpa?: number;
    graduationYear?: number;
    rollNumber?: string;
    inviteCode?: string;
  }): Promise<{ success: boolean; message?: string }> => {
    try {
      const resp = await fetch(`${API_BASE_URL}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      const resData = await resp.json();
      if (resp.ok && resData.success && resData.user && resData.token) {
        startSession(resData);
        return { success: true, message: resData.message || 'Registration successful.' };
      }
      return { success: false, message: resData.message || 'Registration failed.' };
    } catch {
      return {
        success: false,
        message: 'Cannot reach the NEXUS server. Make sure the Spring Boot backend is running on port 8080.'
      };
    }
  };

  const updateProfile = async (updatedFields: Partial<AuthUser>): Promise<{ success: boolean; message?: string }> => {
    if (!user) return { success: false, message: 'No active session found.' };
    const merged: AuthUser = { ...user, ...updatedFields };

    // Admins have no student profile row; keep their edits in the local session only.
    if (user.role !== 'STUDENT') {
      setUser(merged);
      return { success: true, message: 'Profile updated.' };
    }

    try {
      const resp = await fetch(`${API_BASE_URL}/students/profile/${user.id}`, {
        method: 'PUT',
        headers: authHeaders({ 'Content-Type': 'application/json' }),
        body: JSON.stringify({
          name: merged.name,
          branch: merged.branch,
          cgpa: merged.cgpa,
          graduationYear: merged.graduationYear,
          phone: merged.phone,
          college: merged.college,
          degree: merged.degree,
          location: merged.location,
          skills: merged.skills
        })
      });
      const data = await resp.json().catch(() => ({}));
      if (!resp.ok) {
        return { success: false, message: data.message || 'Could not save your profile.' };
      }
      setUser(merged);
      return { success: true, message: 'Profile saved to the database.' };
    } catch {
      return { success: false, message: 'Cannot reach the NEXUS server, so your changes were not saved.' };
    }
  };

  const requestEmailChange = async (newEmail: string): Promise<EmailChangeRequestResult> => {
    if (!user) return { success: false, message: 'You must be logged in to change your email.' };
    const normalizedNew = newEmail.trim().toLowerCase();
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalizedNew)) {
      return { success: false, message: 'Please provide a valid email format.' };
    }
    if (normalizedNew === user.email.toLowerCase()) {
      return { success: false, message: 'The new email must be different from your current email.' };
    }
    try {
      const resp = await fetch(`${API_BASE_URL}/auth/email/request-change`, {
        method: 'POST',
        headers: authHeaders({ 'Content-Type': 'application/json' }),
        body: JSON.stringify({ userId: user.id, currentEmail: user.email, newEmail: normalizedNew })
      });
      const data = await resp.json().catch(() => ({}));
      if (resp.ok) {
        return {
          success: true,
          message: data.message || 'Verification code generated.',
          simulatedOtp: data.verificationCode,
          newEmail: normalizedNew,
          expiresAt: data.expiresAt
        };
      }
      return { success: false, message: data.message || 'Could not start the email change.' };
    } catch {
      return { success: false, message: 'Cannot reach the NEXUS server.' };
    }
  };

  const verifyEmailChange = async (newEmail: string, otpCode: string): Promise<{ success: boolean; message: string }> => {
    if (!user) return { success: false, message: 'No active session.' };
    try {
      const resp = await fetch(`${API_BASE_URL}/auth/email/verify-change`, {
        method: 'POST',
        headers: authHeaders({ 'Content-Type': 'application/json' }),
        body: JSON.stringify({ userId: user.id, newEmail: newEmail.trim().toLowerCase(), otpCode: otpCode.trim() })
      });
      const data = await resp.json().catch(() => ({}));
      if (resp.ok) {
        setUser({ ...user, email: newEmail.trim().toLowerCase() });
        return { success: true, message: data.message || 'Email verified and updated.' };
      }
      return { success: false, message: data.message || 'Invalid or expired verification code.' };
    } catch {
      return { success: false, message: 'Cannot reach the NEXUS server.' };
    }
  };

  const logout = () => {
    setUser(null);
    localStorage.removeItem(STORAGE_KEY);
    localStorage.removeItem(TOKEN_KEY);
  };

  // Expired or rejected token: end the session.
  useEffect(() => {
    const onUnauthorized = () => logout();
    window.addEventListener(UNAUTHORIZED_EVENT, onUnauthorized);
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, onUnauthorized);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: !!user,
        login,
        register,
        updateProfile,
        requestEmailChange,
        verifyEmailChange,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
