import { lazy, Suspense } from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import { AuthProvider } from "./context/AuthProvider";

import ProtectedRoute from "./components/ProtectedRoute";
import MainLayout from "./components/layout/MainLayout";
import PageLoader from "./components/PageLoader";

// Lazy loaded pages

const LoginPage = lazy(() => import("./pages/LoginPage"));

const RegisterPage = lazy(() => import("./pages/RegisterPage"));

const ProjectsPage = lazy(() => import("./pages/ProjectsPage"));

const ProjectDetailPage = lazy(() => import("./pages/ProjectDetailPage"));

const DashboardPage = lazy(() => import("./pages/DashboardPage"));

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Suspense fallback={<PageLoader />}>
          <Routes>
            <Route path="/login" element={<LoginPage />} />

            <Route path="/register" element={<RegisterPage />} />

            <Route element={<ProtectedRoute />}>
              <Route element={<MainLayout />}>
                <Route path="/dashboard" element={<DashboardPage />} />

                <Route path="/projects" element={<ProjectsPage />} />

                <Route
                  path="/projects/:projectId"
                  element={<ProjectDetailPage />}
                />
              </Route>
            </Route>

            <Route path="/" element={<Navigate to="/dashboard" replace />} />

            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </Suspense>
      </AuthProvider>
    </BrowserRouter>
  );
}
