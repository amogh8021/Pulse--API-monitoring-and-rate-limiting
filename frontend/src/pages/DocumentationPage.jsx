import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';
import Brand from '../components/Brand.jsx';
import ThemeToggle from '../components/ThemeToggle.jsx';

export default function DocumentationPage({ theme }) {
  return (
    <div className="landing">
      <header>
        <Brand />
        <ThemeToggle {...theme} />
      </header>
      <main className="docs">
        <h1>Documentation</h1>
        <h2>Set up a monitor</h2>
        <ol>
          <li>Create an account and add an application.</li>
          <li>Register an operator-approved GET endpoint.</li>
          <li>Run the check from API Tester or configure a schedule in Monitor details.</li>
          <li>Open History, Incidents, or Alerts to review results.</li>
        </ol>
        <h2>Monitor statuses</h2>
        <p>
          Operational means the last check passed. Down means an incident is open. Degraded means the
          latest check failed without opening an incident. Pending means no checks have run. Paused means
          the monitor is disabled.
        </p>
        <Link to="/workspace">
          Open workspace <ArrowRight size={16} />
        </Link>
      </main>
    </div>
  );
}
