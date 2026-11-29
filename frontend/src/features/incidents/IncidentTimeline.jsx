import React, { useState } from 'react';
import { monitorPath } from '../../api';
import Load from '../../components/Load';
import useData from '../../hooks/useData';

export default function IncidentTimeline({ monitor, version }) {
  const [before, setBefore] = useState('');
  const incidents = useData(
    monitorPath(monitor) + '/incidents' + (before ? '?before=' + before : ''),
    version,
  );
  return (
    <section className="panel pad">
      <h2>Incident timeline</h2>
      <Load state={incidents}>
        {(rows) => (
          <>
            {rows.length ? (
              rows.map((row) => (
                <div className="list-item" key={row.id}>
                  <b>
                    #{row.id} · {row.outcome.replaceAll('_', ' ')}
                  </b>
                  <p>
                    {new Date(row.openedAt).toLocaleString()} ·{' '}
                    {row.resolvedAt ? 'Recovered ' + new Date(row.resolvedAt).toLocaleString() : 'Open'}
                  </p>
                </div>
              ))
            ) : (
              <p className="empty">No incidents on this page.</p>
            )}
            <div className="actions">
              {before && (
                <button className="button" onClick={() => setBefore('')}>
                  Newest
                </button>
              )}
              {rows.length === 50 && (
                <button className="button" onClick={() => setBefore(rows.at(-1).id)}>
                  Older
                </button>
              )}
            </div>
          </>
        )}
      </Load>
    </section>
  );
}
