import React from 'react';
import { useOutletContext } from 'react-router-dom';
import Load from '../../components/Load';
import AnalyticsDashboard from './AnalyticsDashboard';

export default function AnalyticsPage() {
  const { monitors } = useOutletContext();
  return <Load state={monitors}>{(rows) => <AnalyticsDashboard rows={rows} />}</Load>;
}
