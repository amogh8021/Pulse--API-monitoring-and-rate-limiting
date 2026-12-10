import React from 'react';
import WorkspaceLayout from '../layout/WorkspaceLayout';
import WorkspacePage from '../layout/WorkspacePage';
import OverviewDashboard from '../features/overview/OverviewDashboard';
import { sampleMonitors } from '../features/overview/sampleData';

export default function DemoPage({ theme, sampleOnly = false }) {
  return (
    <WorkspaceLayout theme={theme} demo>
      <WorkspacePage
        title="API Overview"
        description="Explore uptime and latency using sample data."
        demo
        showCreate={!sampleOnly}
      >
        <OverviewDashboard rows={sampleMonitors} range={24} demo />
      </WorkspacePage>
    </WorkspaceLayout>
  );
}
