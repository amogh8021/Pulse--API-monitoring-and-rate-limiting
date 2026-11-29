import React, { useState } from 'react';
import { api } from '../../api';
import useData from '../../hooks/useData.js';
import Load from '../../components/Load.jsx';
import ActionForm from '../../components/ActionForm.jsx';

export default function AdminAccounts() {
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const users = useData('/admin/users?page=' + page, revision);
  return (
    <section className="panel pad">
      <h2>Account access</h2>
      <Load state={users}>
        {({ items, totalItems, size }) => (
          <>
            {items.map((user) => (
              <div key={user.id} className="list-item">
                <b>{user.email}</b>
                <p>
                  #{user.id} · {user.role} · {user.enabled ? 'Enabled' : 'Disabled'}
                </p>
                {user.role === 'USER' && (
                  <ActionForm
                    label={user.enabled ? 'Disable account' : 'Enable account'}
                    submit={async () => {
                      await api('/admin/users/' + user.id + '/status', 'PATCH', {
                        enabled: !user.enabled,
                      });
                      setRevision((value) => value + 1);
                    }}
                  />
                )}
              </div>
            ))}
            <div className="actions">
              <button className="button" disabled={!page} onClick={() => setPage(page - 1)}>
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
