import React from 'react';

export default function TrendChart({ values }) {
  if (values.length < 2) return <p className="empty">Run more checks to see a latency trend.</p>;
  const max = Math.max(1, ...values);
  const points = values.map((value, index) => [
    (index * 740) / (values.length - 1),
    125 - (105 * value) / max,
  ]);
  const line = points.map((point) => point.join(',')).join(' ');
  return (
    <div className="trend" role="img" aria-label="Latency trend from oldest to most recent check">
      <div className="axis">
        <span>{max} ms</span>
        <span>{Math.round(max / 2)} ms</span>
        <span>0 ms</span>
      </div>
      <svg viewBox="0 0 740 128" preserveAspectRatio="none" aria-hidden="true">
        {[25, 75, 125].map((y) => (
          <line key={y} x1="0" x2="740" y1={y} y2={y} />
        ))}
        <polygon points={'0,125 ' + line + ' 740,125'} />
        <polyline points={line} />
      </svg>
    </div>
  );
}
