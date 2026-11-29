import React from 'react';
import { api } from '../../api';
import { Link, useNavigate, useOutletContext } from 'react-router-dom';
import useData from '../../hooks/useData.js';
import Load from '../../components/Load.jsx';
import ActionForm from '../../components/ActionForm.jsx';

export default function CreateMonitorPage() {
  const { refresh, version } = useOutletContext();
  const apps = useData('/applications?size=100', version);
  const navigate = useNavigate();
  return (
    <section className="panel pad narrow">
      <h2>Monitor configuration</h2>
      <Load state={apps}>
        {({ items }) =>
          items.length ? (
            <ActionForm
              label="Create monitor"
              submit={async ({ applicationId, name, url, expectedStatus }) => {
                const monitor = await api('/applications/' + applicationId + '/monitors', 'POST', {
                  name,
                  url,
                  expectedStatus: Number(expectedStatus),
                });
                refresh();
                navigate('/workspace/monitors/' + monitor.id);
              }}
            >
              <label>
                Application
                <select name="applicationId">
                  {items.map((app) => (
                    <option key={app.id} value={app.id}>
                      {app.name}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Monitor name
                <input name="name" required maxLength={100} placeholder="Books API" />
              </label>
              <label>
                Approved GET endpoint
                <input
                  name="url"
                  required
                  type="url"
                  placeholder="http://localhost:8080/actuator/health"
                />
              </label>
              <label>
                Expected HTTP status
                <input
                  name="expectedStatus"
                  type="number"
                  min={200}
                  max={599}
                  defaultValue={200}
                  required
                />
              </label>
            </ActionForm>
          ) : (
            <p>
              Create an <Link to="/workspace/applications">application</Link> first.
            </p>
          )
        }
      </Load>
    </section>
  );
}
