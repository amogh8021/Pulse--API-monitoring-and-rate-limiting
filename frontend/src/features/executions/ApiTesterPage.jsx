import React from 'react';
import { useOutletContext } from 'react-router-dom';
import MonitorPicker from '../monitors/MonitorPicker';
import RunCheckPanel from './RunCheckPanel';
import ExecutionHistory from './ExecutionHistory';

export default function ApiTesterPage() {
  const { refresh, version } = useOutletContext();
  return (
    <MonitorPicker>
      {(monitor) => (
        <React.Fragment key={monitor.id}>
          <RunCheckPanel monitor={monitor} refresh={refresh} />
          <ExecutionHistory monitor={monitor} version={version} />
        </React.Fragment>
      )}
    </MonitorPicker>
  );
}
