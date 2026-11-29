import React, { useState } from 'react';
import { useOutletContext } from 'react-router-dom';
import Load from '../../components/Load';
import OverviewDashboard from './OverviewDashboard';

export default function OverviewPage() {
  const { monitors, version } = useOutletContext();
  const [range, setRange] = useState(24);

  return (
    <Load state={monitors}>
      {(rows) => <OverviewDashboard rows={rows} range={range} version={version} onRange={setRange} />}
    </Load>
  );
}
