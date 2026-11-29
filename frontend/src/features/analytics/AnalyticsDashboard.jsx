import React, { useMemo, useState } from 'react';
import useData from '../../hooks/useData.js';
import Load from '../../components/Load.jsx';

export default function AnalyticsDashboard({ rows }) {
  const [id, setId] = useState('');
  const [range, setRange] = useState(24);
  const from = useMemo(() => new Date(Date.now() - range * 3600000).toISOString(), [range, id]);
  const row = rows.find((item) => String(item.id) === id);
  const state = useData(
    '/analytics?from=' +
      encodeURIComponent(from) +
      (row ? `&applicationId=${row.applicationId}&monitorId=${row.id}` : ''),
  );
  return (
    <section className="panel pad">
      <div className="actions">
        <label>
          Scope
          <select value={id} onChange={(e) => setId(e.target.value)}>
            <option value="">Workspace</option>
            {rows.map((item) => (
              <option value={item.id} key={item.id}>
                {item.application} · {item.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Range
          <select value={range} onChange={(e) => setRange(Number(e.target.value))}>
            <option value={1}>Last hour</option>
            <option value={24}>Last 24 hours</option>
            <option value={168}>Last 7 days</option>
          </select>
        </label>
      </div>
      <Load state={state}>
        {({ summary }) => (
          <div className="analytics-values">
            {Object.entries(summary).map(([key, value]) => (
              <div key={key}>
                <small>{key.replace(/([A-Z])/g, ' $1')}</small>
                <b>
                  {value == null ? '—' : Number(value.toFixed(2))}
                  {value != null && (key.endsWith('Ms') ? ' ms' : key.endsWith('Percent') ? '%' : '')}
                </b>
              </div>
            ))}
          </div>
        )}
      </Load>
    </section>
  );
}
