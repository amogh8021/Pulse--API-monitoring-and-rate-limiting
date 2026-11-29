import React, { useState } from 'react';
import { monitorPath } from '../../api';
import Load from '../../components/Load';
import useData from '../../hooks/useData';
import ExecutionTable from './ExecutionTable';

export default function ExecutionHistory({ monitor, version }) {
  const [page, setPage] = useState(0);
  const history = useData(monitorPath(monitor) + '/executions?page=' + page, version);
  return (
    <section className="panel">
      <div className="panel-heading">
        <h2>Execution history</h2>
      </div>
      <Load state={history}>
        {({ items, totalItems, size }) => (
          <>
            <ExecutionTable rows={items} />
            <div className="actions pad">
              <button className="button" disabled={page === 0} onClick={() => setPage(page - 1)}>
                Previous
              </button>
              <span>Page {page + 1}</span>
              <button
                className="button"
                disabled={(page + 1) * size >= totalItems}
                onClick={() => setPage(page + 1)}
              >
                Next
              </button>
            </div>
          </>
        )}
      </Load>
    </section>
  );
}
