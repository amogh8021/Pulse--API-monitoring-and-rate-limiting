import React from 'react';
import { api, monitorPath } from '../../api';
import ActionForm from '../../components/ActionForm';

export default function MonitorAssertionsForm({ monitor, refresh }) {
  const base = monitorPath(monitor);
  return (
    <section className="panel pad">
      <h2>Response assertions</h2>
      <ActionForm
        label="Save assertions"
        submit={async (values) => {
          await api(base + '/assertions', 'PUT', {
            maxLatencyMs: values.latency ? Number(values.latency) : null,
            expectedMediaType: values.type || null,
          });
          refresh();
        }}
      >
        <label>
          Maximum latency (ms)
          <input
            name="latency"
            type="number"
            min={1}
            max={30000}
            defaultValue={monitor.maxLatencyMs ?? ''}
          />
        </label>
        <label>
          Expected content type
          <input
            name="type"
            maxLength={127}
            defaultValue={monitor.expectedMediaType ?? ''}
            placeholder="application/json"
          />
        </label>
      </ActionForm>
    </section>
  );
}
