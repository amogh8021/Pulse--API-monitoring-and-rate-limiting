import React, { useMemo } from 'react';
import { Link } from 'react-router-dom';
import { Activity, ArrowRight, CircleAlert, Radio, Zap } from 'lucide-react';
import { statusOf } from '../../metrics';
import { sampleLatency } from './sampleData';
import useData from '../../hooks/useData.js';
import Load from '../../components/Load.jsx';
import TrendChart from '../../components/TrendChart.jsx';
import MonitorTable from '../monitors/MonitorTable.jsx';

export default function OverviewDashboard({ rows, demo, range, onRange, version }) {
  const from = useMemo(() => new Date(Date.now() - range * 3600000).toISOString(), [range, version]);
  const analytics = useData(demo ? null : '/analytics?from=' + encodeURIComponent(from), version);
  const trend = useData(demo ? null : '/overview/latency?hours=' + range, version);
  const summary = demo ? { averageMs: 248, availabilityPercent: 99.82 } : analytics.data?.summary;
  const cards = [
    ['Total monitors', rows.length, Radio, 'blue'],
    ...[
      ['Operational', Activity, 'green'],
      ['Down', CircleAlert, 'red'],
      ['Degraded', Zap, 'orange'],
    ].map(([label, icon, color]) => [
      label,
      rows.filter((row) => statusOf(row) === label).length,
      icon,
      color,
    ]),
  ];
  return (
    <>
      <div className="cards">
        {cards.map(([label, value, Icon, color]) => (
          <div className="panel metric" key={label}>
            <span className={'metric-icon ' + color}>
              <Icon size={18} />
            </span>
            <span>{label}</span>
            <strong>{value}</strong>
          </div>
        ))}
      </div>
      <div className="panel graph">
        <div className="panel-heading">
          <div>
            <h2>Response time</h2>
            <p>Average recorded check latency</p>
          </div>
          {demo ? (
            <span className="button">24 hours</span>
          ) : (
            <select
              aria-label="Analytics range"
              value={range}
              onChange={(e) => onRange(Number(e.target.value))}
            >
              <option value={1}>Last hour</option>
              <option value={24}>Last 24 hours</option>
              <option value={168}>Last 7 days</option>
            </select>
          )}
        </div>
        <strong className="graph-number">
          {summary?.averageMs == null ? '—' : Math.round(summary.averageMs) + ' ms'}
        </strong>
        {demo ? (
          <TrendChart values={sampleLatency} />
        ) : (
          <Load state={trend}>
            {(points) => <TrendChart values={points.map((point) => point.averageMs)} />}
          </Load>
        )}
        {!demo && (
          <Load state={analytics}>
            {({ summary: data }) => (
              <div className="analytics-values">
                {[
                  [
                    'Availability',
                    data.availabilityPercent == null ? '—' : data.availabilityPercent.toFixed(2) + '%',
                  ],
                  ['Checks', data.totalChecks],
                  ['P95 latency', data.p95Ms == null ? '—' : Math.round(data.p95Ms) + ' ms'],
                ].map(([label, value]) => (
                  <div key={label}>
                    <small>{label}</small>
                    <b>{value}</b>
                  </div>
                ))}
              </div>
            )}
          </Load>
        )}
      </div>
      <section className="panel">
        <div className="panel-heading">
          <h2>Recent monitors</h2>
          {!demo && (
            <Link to="/workspace/monitors">
              View all <ArrowRight size={15} />
            </Link>
          )}
        </div>
        <MonitorTable rows={rows.slice(0, 5)} preview={demo} />
      </section>
    </>
  );
}
