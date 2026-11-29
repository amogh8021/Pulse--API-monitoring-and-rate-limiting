import React, { useState } from 'react';
import MonitorTable from './MonitorTable.jsx';

export default function MonitorList({ rows }) {
  const [search, setSearch] = useState('');
  return (
    <section className="panel">
      <div className="panel-heading">
        <input
          aria-label="Search monitors"
          placeholder="Search monitors…"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </div>
      <MonitorTable
        rows={rows.filter((row) =>
          [row.name, row.application, row.url].some((value) =>
            value.toLowerCase().includes(search.toLowerCase()),
          ),
        )}
      />
    </section>
  );
}
