import React from 'react';
import { useOutletContext } from 'react-router-dom';
import MonitorPicker from '../monitors/MonitorPicker';
import ExecutionHistory from './ExecutionHistory';

export default function HistoryPage() {
  const { version } = useOutletContext();
  return (
    <MonitorPicker>
      {(monitor) => <ExecutionHistory key={monitor.id} monitor={monitor} version={version} />}
    </MonitorPicker>
  );
}
