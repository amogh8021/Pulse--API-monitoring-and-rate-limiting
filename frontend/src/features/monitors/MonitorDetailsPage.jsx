import React from 'react';
import { Link, useOutletContext, useParams } from 'react-router-dom';
import Load from '../../components/Load';
import RunCheckPanel from '../executions/RunCheckPanel';
import ExecutionHistory from '../executions/ExecutionHistory';
import MonitorScheduleForm from './MonitorScheduleForm';
import MonitorAssertionsForm from './MonitorAssertionsForm';
import MonitorCredentialsForm from './MonitorCredentialsForm';

export default function MonitorDetailsPage() {
  const { id } = useParams();
  const { monitors, refresh, version } = useOutletContext();

  return (
    <Load state={monitors}>
      {(rows) => {
        const monitor = rows.find((row) => String(row.id) === id);
        if (!monitor) {
          return (
            <p className="empty">
              No monitor available. <Link to="/workspace/monitors/new">Create a monitor</Link>
            </p>
          );
        }

        return (
          <React.Fragment key={id}>
            <RunCheckPanel monitor={monitor} refresh={refresh} />
            <div className="split">
              <MonitorScheduleForm monitor={monitor} refresh={refresh} />
              <MonitorAssertionsForm monitor={monitor} refresh={refresh} />
              <MonitorCredentialsForm monitor={monitor} />
            </div>
            <ExecutionHistory monitor={monitor} version={version} />
          </React.Fragment>
        );
      }}
    </Load>
  );
}
