import React, { useState } from 'react';
import { Link, useOutletContext } from 'react-router-dom';
import Load from '../../components/Load';

export default function MonitorPicker({ children }) {
  const { monitors } = useOutletContext();
  const [selectedId, setSelectedId] = useState('');

  return (
    <Load state={monitors}>
      {(rows) => {
        const monitor = rows.find((row) => String(row.id) === selectedId) ?? rows[0];
        if (!monitor) {
          return (
            <p className="empty">
              No monitor available. <Link to="/workspace/monitors/new">Create a monitor</Link>
            </p>
          );
        }

        return (
          <>
            <label className="selector">
              Monitor
              <select value={monitor.id} onChange={(event) => setSelectedId(event.target.value)}>
                {rows.map((row) => (
                  <option key={row.id} value={row.id}>
                    {row.application} · {row.name}
                  </option>
                ))}
              </select>
            </label>
            {children(monitor)}
          </>
        );
      }}
    </Load>
  );
}
