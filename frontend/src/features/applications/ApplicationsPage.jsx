import React from 'react';
import { api } from '../../api';
import { useOutletContext } from 'react-router-dom';
import useData from '../../hooks/useData.js';
import Load from '../../components/Load.jsx';
import ActionForm from '../../components/ActionForm.jsx';

export default function ApplicationsPage() {
  const { refresh, version } = useOutletContext();
  const apps = useData('/applications?size=100', version);
  return (
    <div className="split">
      <section className="panel pad">
        <h2>Applications</h2>
        <Load state={apps}>
          {({ items }) =>
            items.length ? (
              items.map((app) => (
                <details className="list-item" key={app.id}>
                  <summary>{app.name}</summary>
                  <ActionForm
                    label="Rename"
                    submit={async ({ name }) => {
                      await api('/applications/' + app.id, 'PUT', { name });
                      refresh();
                    }}
                  >
                    <label>
                      Application name
                      <input name="name" maxLength={100} defaultValue={app.name} required />
                    </label>
                  </ActionForm>
                </details>
              ))
            ) : (
              <p className="empty">Create an application to group related monitors.</p>
            )
          }
        </Load>
      </section>
      <section className="panel pad">
        <h2>New application</h2>
        <ActionForm
          reset
          label="Create application"
          submit={async ({ name }) => {
            await api('/applications', 'POST', { name });
            refresh();
          }}
        >
          <label>
            Application name
            <input name="name" maxLength={100} placeholder="Bookstore" required />
          </label>
        </ActionForm>
      </section>
    </div>
  );
}
