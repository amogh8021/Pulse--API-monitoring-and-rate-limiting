import React from 'react';

export default function ExecutionTable({ rows }) {
  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            <th>Checked at</th>
            <th>Outcome</th>
            <th>HTTP status</th>
            <th>Latency</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((check) => (
            <tr key={check.id}>
              <td>{new Date(check.checkedAt).toLocaleString()}</td>
              <td>{check.outcome.replaceAll('_', ' ')}</td>
              <td>{check.statusCode ?? '—'}</td>
              <td>{check.durationMs} ms</td>
            </tr>
          ))}
        </tbody>
      </table>
      {!rows.length && <p className="empty">No checks recorded yet.</p>}
    </div>
  );
}
