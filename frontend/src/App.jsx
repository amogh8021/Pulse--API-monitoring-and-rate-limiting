import React from 'react';
import { BrowserRouter, HashRouter, Navigate, Route, Routes } from 'react-router-dom';
import AdminPage from './features/admin/AdminPage';
import AlertsPage from './features/alerts/AlertsPage';
import AnalyticsPage from './features/analytics/AnalyticsPage';
import ApplicationsPage from './features/applications/ApplicationsPage';
import AuthPage from './features/auth/AuthPage';
import ProtectedWorkspace from './features/auth/ProtectedWorkspace';
import ApiTesterPage from './features/executions/ApiTesterPage';
import HistoryPage from './features/executions/HistoryPage';
import IncidentsPage from './features/incidents/IncidentsPage';
import CreateMonitorPage from './features/monitors/CreateMonitorPage';
import MonitorDetailsPage from './features/monitors/MonitorDetailsPage';
import MonitorListPage from './features/monitors/MonitorListPage';
import OverviewPage from './features/overview/OverviewPage';
import SettingsPage from './features/settings/SettingsPage';
import useTheme from './hooks/useTheme';
import WorkspacePage from './layout/WorkspacePage';
import DemoPage from './pages/DemoPage';
import DocumentationPage from './pages/DocumentationPage';
import LandingPage from './pages/LandingPage';

export default function App() {
  const theme = useTheme();

  if (import.meta.env.VITE_SAMPLE_ONLY === 'true') {
    return (
      <HashRouter>
        <Routes>
          <Route path="/demo" element={<DemoPage theme={theme} sampleOnly />} />
          <Route path="/docs" element={<DocumentationPage theme={theme} sampleOnly />} />
          <Route path="*" element={<Navigate to="/demo" replace />} />
        </Routes>
      </HashRouter>
    );
  }

  const Router = import.meta.env.VITE_HASH_ROUTER === 'true' ? HashRouter : BrowserRouter;

  return (
    <Router>
      <Routes>
        <Route path="/" element={<LandingPage theme={theme} />} />
        <Route path="/demo" element={<DemoPage theme={theme} />} />
        <Route path="/docs" element={<DocumentationPage theme={theme} />} />
        <Route path="/login" element={<AuthPage key="login" />} />
        <Route path="/register" element={<AuthPage key="register" register />} />
        <Route path="/workspace" element={<ProtectedWorkspace theme={theme} />}>
          <Route
            index
            element={
              <WorkspacePage title="API Overview" description="Monitor your infrastructure.">
                <OverviewPage />
              </WorkspacePage>
            }
          />
          <Route
            path="applications"
            element={
              <WorkspacePage title="Applications" description="Group your endpoints by service.">
                <ApplicationsPage />
              </WorkspacePage>
            }
          />
          <Route
            path="monitors"
            element={
              <WorkspacePage
                title="Monitors"
                description="Track configured endpoints and their current status."
              >
                <MonitorListPage />
              </WorkspacePage>
            }
          />
          <Route
            path="monitors/new"
            element={
              <WorkspacePage
                title="Create monitor"
                description="Register an approved API endpoint."
                showCreate={false}
              >
                <CreateMonitorPage />
              </WorkspacePage>
            }
          />
          <Route
            path="monitors/:id"
            element={
              <WorkspacePage
                title="Monitor details"
                description="Inspect monitoring results and configuration."
              >
                <MonitorDetailsPage />
              </WorkspacePage>
            }
          />
          <Route
            path="tester"
            element={
              <WorkspacePage
                title="API Tester"
                description="Run a GET check against a registered monitor."
              >
                <ApiTesterPage />
              </WorkspacePage>
            }
          />
          <Route
            path="history"
            element={
              <WorkspacePage title="History" description="Inspect monitoring results.">
                <HistoryPage />
              </WorkspacePage>
            }
          />
          <Route
            path="incidents"
            element={
              <WorkspacePage
                title="Incidents"
                description="Inspect monitoring results and configuration."
              >
                <IncidentsPage />
              </WorkspacePage>
            }
          />
          <Route
            path="alerts"
            element={
              <WorkspacePage title="Alerts" description="Review incident and recovery notifications.">
                <AlertsPage />
              </WorkspacePage>
            }
          />
          <Route
            path="analytics"
            element={
              <WorkspacePage
                title="Analytics"
                description="Review availability and latency across recorded checks."
              >
                <AnalyticsPage />
              </WorkspacePage>
            }
          />
          <Route
            path="settings"
            element={
              <WorkspacePage title="Settings" description="Manage your workspace preferences.">
                <SettingsPage />
              </WorkspacePage>
            }
          />
          <Route
            path="admin"
            element={
              <WorkspacePage title="Administration" description="Manage account access.">
                <AdminPage />
              </WorkspacePage>
            }
          />
          <Route path="*" element={<Navigate to="/workspace" replace />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Router>
  );
}
