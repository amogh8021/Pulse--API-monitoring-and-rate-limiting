import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Activity, Radio } from 'lucide-react';
import { sampleMonitors } from '../features/overview/sampleData';
import Brand from '../components/Brand.jsx';
import ThemeToggle from '../components/ThemeToggle.jsx';
import MonitorTable from '../features/monitors/MonitorTable.jsx';

export default function LandingPage({ theme }) {
  return (
    <div className="landing">
      <header>
        <Brand />
        <nav>
          <Link to="/docs">Documentation</Link>
          <Link to="/login">Sign in</Link>
          <ThemeToggle {...theme} />
        </nav>
      </header>
      <main className="hero">
        <p className="kicker">
          <Radio size={15} /> API MONITORING
        </p>
        <h1>
          Know when your
          <br />
          APIs need attention.
        </h1>
        <p>
          Track availability, measure response times, and follow incidents from detection to recovery.
        </p>
        <div className="actions">
          <Link className="primary" to="/register">
            Create account <ArrowRight size={16} />
          </Link>
          <Link className="button" to="/demo">
            Explore sample workspace
          </Link>
        </div>
        <div className="hero-preview">
          <div className="panel-title">
            <Activity size={17} /> Workspace preview <small>Sample data</small>
          </div>
          <MonitorTable rows={sampleMonitors.slice(0, 3)} preview />
        </div>
      </main>
    </div>
  );
}
