import React from 'react';
import { api, monitorPath } from '../../api';
import ActionForm from '../../components/ActionForm';

export default function MonitorCredentialsForm({ monitor }) {
  const base = monitorPath(monitor);
  return (
    <section className="panel pad">
      <h2>HTTPS bearer credential</h2>
      <ActionForm
        label="Replace token"
        reset
        submit={({ token }) => api(base + '/credentials', 'PUT', { bearerToken: token })}
      >
        <label>
          Bearer token
          <input name="token" type="password" maxLength={4096} required autoComplete="off" />
        </label>
      </ActionForm>
      <ActionForm label="Remove token" submit={() => api(base + '/credentials', 'DELETE')} />
    </section>
  );
}
