import React from 'react';
import { useOutletContext } from 'react-router-dom';
import Load from '../../components/Load.jsx';
import ThemeToggle from '../../components/ThemeToggle.jsx';

export default function SettingsPage() {
  const { profile, theme } = useOutletContext();
  return (
    <Load state={profile}>
      {(user) => (
        <section className="panel pad narrow">
          <h2>Account</h2>
          <p>{user.email}</p>
          <p>Role: {user.role}</p>
          <div className="actions">
            <span>Appearance</span>
            <ThemeToggle {...theme} />
          </div>
          <h2>Rate limits</h2>
          <p>
            120 workspace requests and up to 10 manual checks per minute. Limits apply to this API
            instance.
          </p>
        </section>
      )}
    </Load>
  );
}
