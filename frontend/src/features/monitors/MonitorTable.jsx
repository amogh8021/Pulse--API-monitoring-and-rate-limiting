import React from 'react';
import { Link } from 'react-router-dom';
import { Globe } from 'lucide-react';
import { statusOf } from '../../metrics';
import StatusBadge from '../../components/StatusBadge.jsx';

export default function MonitorTable({ rows, preview }) {
  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            <th>Monitor</th>
            <th>Status</th>
            <th>Latency</th>
            <th>Application</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.id}>
              <td>
                <div className="monitor-name">
                  <span className="row-icon">
                    <Globe size={16} />
                  </span>
                  <div>
                    {preview ? (
                      <b>{row.name}</b>
                    ) : (
                      <Link to={'/workspace/monitors/' + row.id}>{row.name}</Link>
                    )}
                    <small>{row.url}</small>
                  </div>
                </div>
              </td>
              <td>
                <StatusBadge label={statusOf(row)} />
              </td>
              <td className="mono">
                {row.durationMs != null && row.outcome !== 'TIMEOUT' ? row.durationMs + ' ms' : '—'}
              </td>
              <td>{row.application}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {!rows.length && <p className="empty">No monitors match this view.</p>}
    </div>
  );
}
