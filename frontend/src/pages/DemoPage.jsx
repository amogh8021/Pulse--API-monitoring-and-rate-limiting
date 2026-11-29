import React from 'react';
import WorkspaceLayout from '../layout/WorkspaceLayout';
import WorkspacePage from '../layout/WorkspacePage';
import OverviewDashboard from '../features/overview/OverviewDashboard';
import { sampleMonitors } from '../features/overview/sampleData';

export default function DemoPage({ theme }) {
  return (
    <WorkspaceLayout theme={theme} demo>
      <WorkspacePage title="API Overview" description="Explore monitoring with sample data." demo>
        <OverviewDashboard rows={sampleMonitors} range={24} demo />
      </WorkspacePage>
    </WorkspaceLayout>
  );
}
