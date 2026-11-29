import React, { useEffect, useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  Bell,
  BookOpen,
  ChartNoAxesCombined,
  CircleAlert,
  Clock,
  Folder,
  LayoutGrid,
  LogOut,
  Radio,
  Settings,
  Shield,
  Terminal,
} from 'lucide-react';
import { logout } from '../api';
import Brand from '../components/Brand';
import ThemeToggle from '../components/ThemeToggle';
import useData from '../hooks/useData';

const menu = [
  ['Overview', '', LayoutGrid],
  ['Applications', 'applications', Folder],
  ['Monitors', 'monitors', Radio],
  ['API Tester', 'tester', Terminal],
  ['History', 'history', Clock],
  ['Incidents', 'incidents', CircleAlert],
  ['Alerts', 'alerts', Bell],
  ['Analytics', 'analytics', ChartNoAxesCombined],
  ['Settings', 'settings', Settings],
];

export default function WorkspaceLayout({ theme, demo = false, children }) {
  const profile = useData(demo ? null : '/auth/me');
  const [version, setVersion] = useState(0);
  const monitors = useData(demo ? null : '/overview', version);
  const navigate = useNavigate();

  useEffect(() => {
    if (demo) return;
    const endSession = () => navigate('/login', { replace: true });
    window.addEventListener('pulse-session-ended', endSession);
    return () => window.removeEventListener('pulse-session-ended', endSession);
  }, [demo, navigate]);

  function refresh() {
    setVersion((current) => current + 1);
  }

  async function signOut() {
    try {
      await logout();
    } catch {
      // The local session was already cleared.
    } finally {
      navigate('/login', { replace: true });
    }
  }

  return (
    <div className="workspace">
      <aside>
        <Brand />
        <p className="nav-heading">WORKSPACE</p>
        {menu.map(([name, path, Icon], i) =>
          demo ? (
            i === 0 && (
              <NavLink key={name} to="/demo">
                <Icon size={17} />
                {name}
              </NavLink>
            )
          ) : (
            <React.Fragment key={name}>
              {i === 4 && <p className="nav-heading">OBSERVABILITY</p>}
              <NavLink end={!path || path === 'monitors'} to={'/workspace' + (path ? '/' + path : '')}>
                <Icon size={17} />
                {name}
              </NavLink>
            </React.Fragment>
          ),
        )}
        {profile.data?.role === 'ADMIN' && (
          <NavLink to="/workspace/admin">
            <Shield size={17} />
            Admin
          </NavLink>
        )}
        <div className="sidebar-bottom">
          <Link to="/docs">
            <BookOpen size={17} />
            Documentation
          </Link>
          {!demo && (
            <button onClick={signOut}>
              <LogOut size={17} />
              Sign out
            </button>
          )}
        </div>
      </aside>
      <div className="workspace-body">
        <header>
          <span>
            <Radio size={16} /> {demo ? 'Sample workspace' : 'Monitoring workspace'}
          </span>
          <ThemeToggle {...theme} />
        </header>
        <main>{children ?? <Outlet context={{ theme, profile, monitors, version, refresh }} />}</main>
      </div>
    </div>
  );
}
