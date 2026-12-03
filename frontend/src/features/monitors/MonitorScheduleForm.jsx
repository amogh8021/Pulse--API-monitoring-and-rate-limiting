import React from 'react';
import { api, monitorPath } from '../../api';
import ActionForm from '../../components/ActionForm';

export default function MonitorScheduleForm({ monitor, refresh }) {
  const base = monitorPath(monitor);
  return (
    <section className="panel pad">
      <h2>Schedule</h2>
      <ActionForm
        label="Save schedule"
        submit={async (values) => {
          await api(base + '/schedule', 'PUT', {
            enabled: values.enabled === 'on',
            intervalSeconds: values.interval ? Number(values.interval) : null,
            failureThreshold: Number(values.threshold),
            recoveryThreshold: Number(values.recoveryThreshold),
          });
          refresh();
        }}
      >
        <label className="inline">
          <input type="checkbox" name="enabled" defaultChecked={monitor.enabled} /> Monitoring enabled
        </label>
        <label>
          Interval in seconds
          <input
            name="interval"
            type="number"
            min={60}
            max={86400}
            defaultValue={monitor.intervalSeconds ?? ''}
            placeholder="Manual only"
          />
        </label>
        <label>
          Consecutive failures to open incident
          <input
            name="threshold"
            type="number"
            min={1}
            max={10}
            defaultValue={monitor.failureThreshold}
            required
          />
        </label>
        <label>
          Consecutive successes to resolve incident
          <input
            name="recoveryThreshold"
            type="number"
            min={1}
            max={10}
            defaultValue={monitor.recoveryThreshold ?? 1}
            required
          />
        </label>
      </ActionForm>
    </section>
  );
}
