import React from 'react';
import { Navigate } from 'react-router-dom';
import { hasSession } from '../../api';
import WorkspaceLayout from '../../layout/WorkspaceLayout';

export default function ProtectedWorkspace({ theme }) {
  return hasSession() ? <WorkspaceLayout theme={theme} /> : <Navigate to="/login" replace />;
}
