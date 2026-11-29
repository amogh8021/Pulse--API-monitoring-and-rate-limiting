import React, { useState } from 'react';
import { api, monitorPath } from '../../api';
import ActionForm from '../../components/ActionForm';
import { statusOf } from '../../metrics';
import StatusBadge from '../../components/StatusBadge';
import ExecutionTable from './ExecutionTable';

export default function RunCheckPanel({ monitor, refresh }) {
  const base = monitorPath(monitor);
  const [result, setResult] = useState(null);
  return (
    <section className="panel pad">
      <div className="actions">
        <StatusBadge label={statusOf(monitor)} />
        <span className="mono">GET {monitor.url}</span>
      </div>
      <ActionForm
        label="Run check"
        submit={async () => {
          setResult(null);
          setResult(await api(base + '/executions', 'POST'));
          refresh();
        }}
      />
      {result && <ExecutionTable rows={[result]} />}
    </section>
  );
}
