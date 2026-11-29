import React from 'react';
import { useOutletContext } from 'react-router-dom';
import Load from '../../components/Load';
import MonitorList from './MonitorList';

export default function MonitorListPage() {
  const { monitors } = useOutletContext();
  return <Load state={monitors}>{(rows) => <MonitorList rows={rows} />}</Load>;
}
