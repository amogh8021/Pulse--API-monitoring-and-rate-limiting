import React from 'react';
import { useOutletContext } from 'react-router-dom';
import MonitorPicker from '../monitors/MonitorPicker';
import IncidentTimeline from './IncidentTimeline';

export default function IncidentsPage() {
  const { version } = useOutletContext();
  return (
    <MonitorPicker>
      {(monitor) => <IncidentTimeline key={monitor.id} monitor={monitor} version={version} />}
    </MonitorPicker>
  );
}
